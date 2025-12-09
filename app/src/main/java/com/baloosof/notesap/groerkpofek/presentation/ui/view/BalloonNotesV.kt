package com.baloosof.notesap.groerkpofek.presentation.ui.view

import android.content.DialogInterface
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.ValueCallback
import android.widget.FrameLayout
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.baloosof.notesap.groerkpofek.presentation.app.BalloonNotesApplication
import com.baloosof.notesap.groerkpofek.presentation.ui.load.BalloonNotesLoadFragment
import org.koin.android.ext.android.inject

class BalloonNotesV : Fragment(){

    private lateinit var balloonNotesPhoto: Uri
    private var balloonNotesFilePathFromChrome: ValueCallback<Array<Uri>>? = null

    private val balloonNotesTakeFile: ActivityResultLauncher<PickVisualMediaRequest> = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) {
        balloonNotesFilePathFromChrome?.onReceiveValue(arrayOf(it ?: Uri.EMPTY))
        balloonNotesFilePathFromChrome = null
    }

    private val balloonNotesTakePhoto: ActivityResultLauncher<Uri> = registerForActivityResult(ActivityResultContracts.TakePicture()) {
        if (it) {
            balloonNotesFilePathFromChrome?.onReceiveValue(arrayOf(balloonNotesPhoto))
            balloonNotesFilePathFromChrome = null
        } else {
            balloonNotesFilePathFromChrome?.onReceiveValue(null)
            balloonNotesFilePathFromChrome = null
        }
    }

    private val balloonNotesDataStore by activityViewModels<BalloonNotesDataStore>()


    private val balloonNotesViFun by inject<BalloonNotesViFun>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "Fragment onCreate")
        CookieManager.getInstance().setAcceptCookie(true)
        requireActivity().onBackPressedDispatcher.addCallback(this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (balloonNotesDataStore.balloonNotesView.canGoBack()) {
                        balloonNotesDataStore.balloonNotesView.goBack()
                        Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "WebView can go back")
                    } else if (balloonNotesDataStore.balloonNotesViList.size > 1) {
                        Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "WebView can`t go back")
                        balloonNotesDataStore.balloonNotesViList.removeAt(balloonNotesDataStore.balloonNotesViList.lastIndex)
                        Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "WebView list size ${balloonNotesDataStore.balloonNotesViList.size}")
                        balloonNotesDataStore.balloonNotesView.destroy()
                        val previousWebView = balloonNotesDataStore.balloonNotesViList.last()
                        balloonNotesAttachWebViewToContainer(previousWebView)
                        balloonNotesDataStore.balloonNotesView = previousWebView
                    }
                }

            })
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        if (balloonNotesDataStore.balloonNotesIsFirstCreate) {
            balloonNotesDataStore.balloonNotesIsFirstCreate = false
            balloonNotesDataStore.balloonNotesContainerView = FrameLayout(requireContext()).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                id = View.generateViewId()
            }
            return balloonNotesDataStore.balloonNotesContainerView
        } else {
            return balloonNotesDataStore.balloonNotesContainerView
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "onViewCreated")
        if (balloonNotesDataStore.balloonNotesViList.isEmpty()) {
            balloonNotesDataStore.balloonNotesView = BalloonNotesVi(requireContext(), object :
                BalloonNotesCallBack {
                override fun balloonNotesHandleCreateWebWindowRequest(balloonNotesVi: BalloonNotesVi) {
                    balloonNotesDataStore.balloonNotesViList.add(balloonNotesVi)
                    Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "WebView list size = ${balloonNotesDataStore.balloonNotesViList.size}")
                    Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "CreateWebWindowRequest")
                    balloonNotesDataStore.balloonNotesView = balloonNotesVi
                    balloonNotesVi.balloonNotesSetFileChooserHandler { callback ->
                        balloonNotesHandleFileChooser(callback)
                    }
                    balloonNotesAttachWebViewToContainer(balloonNotesVi)
                }

            }, balloonNotesWindow = requireActivity().window).apply {
                balloonNotesSetFileChooserHandler { callback ->
                    balloonNotesHandleFileChooser(callback)
                }
            }
            balloonNotesDataStore.balloonNotesView.balloonNotesFLoad(arguments?.getString(
                BalloonNotesLoadFragment.BALLOON_NOTES_D) ?: "")
//            ejvview.fLoad("www.google.com")
            balloonNotesDataStore.balloonNotesViList.add(balloonNotesDataStore.balloonNotesView)
            balloonNotesAttachWebViewToContainer(balloonNotesDataStore.balloonNotesView)
        } else {
            balloonNotesDataStore.balloonNotesViList.forEach { webView ->
                webView.balloonNotesSetFileChooserHandler { callback ->
                    balloonNotesHandleFileChooser(callback)
                }
            }
            balloonNotesDataStore.balloonNotesView = balloonNotesDataStore.balloonNotesViList.last()

            balloonNotesAttachWebViewToContainer(balloonNotesDataStore.balloonNotesView)
        }
        Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "WebView list size = ${balloonNotesDataStore.balloonNotesViList.size}")
    }

    private fun balloonNotesHandleFileChooser(callback: ValueCallback<Array<Uri>>?) {
        Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "handleFileChooser called, callback: ${callback != null}")

        balloonNotesFilePathFromChrome = callback

        val listItems: Array<out String> = arrayOf("Select from file", "To make a photo")
        val listener = DialogInterface.OnClickListener { _, which ->
            when (which) {
                0 -> {
                    Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "Launching file picker")
                    balloonNotesTakeFile.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
                1 -> {
                    Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "Launching camera")
                    balloonNotesPhoto = balloonNotesViFun.balloonNotesSavePhoto()
                    balloonNotesTakePhoto.launch(balloonNotesPhoto)
                }
            }
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Choose a method")
            .setItems(listItems, listener)
            .setCancelable(true)
            .setOnCancelListener {
                Log.d(BalloonNotesApplication.BALLOON_NOTES_MAIN_TAG, "File chooser canceled")
                callback?.onReceiveValue(null)
                balloonNotesFilePathFromChrome = null
            }
            .create()
            .show()
    }

    private fun balloonNotesAttachWebViewToContainer(w: BalloonNotesVi) {
        balloonNotesDataStore.balloonNotesContainerView.post {
            (w.parent as? ViewGroup)?.removeView(w)
            balloonNotesDataStore.balloonNotesContainerView.removeAllViews()
            balloonNotesDataStore.balloonNotesContainerView.addView(w)
        }
    }


}
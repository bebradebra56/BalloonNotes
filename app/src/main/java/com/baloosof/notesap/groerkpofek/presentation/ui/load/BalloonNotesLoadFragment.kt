package com.baloosof.notesap.groerkpofek.presentation.ui.load

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.baloosof.notesap.MainActivity
import com.baloosof.notesap.R
import com.baloosof.notesap.databinding.FragmentLoadBalloonNotesBinding
import com.baloosof.notesap.groerkpofek.data.shar.BalloonNotesSharedPreference
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel


class BalloonNotesLoadFragment : Fragment(R.layout.fragment_load_balloon_notes) {
    private lateinit var balloonNotesLoadBinding: FragmentLoadBalloonNotesBinding

    private val balloonNotesLoadViewModel by viewModel<BalloonNotesLoadViewModel>()

    private val balloonNotesSharedPreference by inject<BalloonNotesSharedPreference>()

    private var balloonNotesUrl = ""

    private val balloonNotesRequestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            balloonNotesNavigateToSuccess(balloonNotesUrl)
        } else {
            if (shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)) {
                balloonNotesSharedPreference.balloonNotesNotificationRequest =
                    (System.currentTimeMillis() / 1000) + 259200
                balloonNotesNavigateToSuccess(balloonNotesUrl)
            } else {
                balloonNotesNavigateToSuccess(balloonNotesUrl)
            }
        }
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        balloonNotesLoadBinding = FragmentLoadBalloonNotesBinding.bind(view)

        balloonNotesLoadBinding.balloonNotesGrandButton.setOnClickListener {
            val balloonNotesPermission = Manifest.permission.POST_NOTIFICATIONS
            balloonNotesRequestNotificationPermission.launch(balloonNotesPermission)
            balloonNotesSharedPreference.balloonNotesNotificationRequestedBefore = true
        }

        balloonNotesLoadBinding.balloonNotesSkipButton.setOnClickListener {
            balloonNotesSharedPreference.balloonNotesNotificationRequest =
                (System.currentTimeMillis() / 1000) + 259200
            balloonNotesNavigateToSuccess(balloonNotesUrl)
        }

        lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                balloonNotesLoadViewModel.balloonNotesHomeScreenState.collect {
                    when (it) {
                        is BalloonNotesLoadViewModel.BalloonNotesHomeScreenState.BalloonNotesLoading -> {

                        }

                        is BalloonNotesLoadViewModel.BalloonNotesHomeScreenState.BalloonNotesError -> {
                            requireActivity().startActivity(
                                Intent(
                                    requireContext(),
                                    MainActivity::class.java
                                )
                            )
                            requireActivity().finish()
                        }

                        is BalloonNotesLoadViewModel.BalloonNotesHomeScreenState.BalloonNotesSuccess -> {
                            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.S_V2) {
                                val balloonNotesPermission = Manifest.permission.POST_NOTIFICATIONS
                                val balloonNotesPermissionRequestedBefore = balloonNotesSharedPreference.balloonNotesNotificationRequestedBefore

                                if (ContextCompat.checkSelfPermission(requireContext(), balloonNotesPermission) == PackageManager.PERMISSION_GRANTED) {
                                    balloonNotesNavigateToSuccess(it.data)
                                } else if (!balloonNotesPermissionRequestedBefore && (System.currentTimeMillis() / 1000 > balloonNotesSharedPreference.balloonNotesNotificationRequest)) {
                                    // первый раз — показываем UI для запроса
                                    balloonNotesLoadBinding.balloonNotesNotiGroup.visibility = View.VISIBLE
                                    balloonNotesLoadBinding.balloonNotesLoadingGroup.visibility = View.GONE
                                    balloonNotesUrl = it.data
                                } else if (shouldShowRequestPermissionRationale(balloonNotesPermission)) {
                                    // временный отказ — через 3 дня можно показать
                                    if (System.currentTimeMillis() / 1000 > balloonNotesSharedPreference.balloonNotesNotificationRequest) {
                                        balloonNotesLoadBinding.balloonNotesNotiGroup.visibility = View.VISIBLE
                                        balloonNotesLoadBinding.balloonNotesLoadingGroup.visibility = View.GONE
                                        balloonNotesUrl = it.data
                                    } else {
                                        balloonNotesNavigateToSuccess(it.data)
                                    }
                                } else {
                                    // навсегда отклонено — просто пропускаем
                                    balloonNotesNavigateToSuccess(it.data)
                                }
                            } else {
                                balloonNotesNavigateToSuccess(it.data)
                            }
                        }

                        BalloonNotesLoadViewModel.BalloonNotesHomeScreenState.BalloonNotesNotInternet -> {
                            balloonNotesLoadBinding.balloonNotesStateGroup.visibility = View.VISIBLE
                            balloonNotesLoadBinding.balloonNotesLoadingGroup.visibility = View.GONE
                        }
                    }
                }
            }
        }
    }


    private fun balloonNotesNavigateToSuccess(data: String) {
        findNavController().navigate(
            R.id.action_balloonNotesLoadFragment_to_balloonNotesV,
            bundleOf(BALLOON_NOTES_D to data)
        )
    }

    companion object {
        const val BALLOON_NOTES_D = "balloonNotesData"
    }
}
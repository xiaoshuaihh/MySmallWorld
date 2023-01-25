package com.example.mysmallworld.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mysmallworld.model.entity.GobangPointEntityPost

class GobangReplayViewModel(): ViewModel() {

    var replayStep by mutableStateOf(-1)
        private set

    fun upReplayStep() {
        replayStep ++
    }

    fun downReplayStep() {
        replayStep --
    }

    var isReplaying by mutableStateOf(false)
        private set

    fun notIsReplaying() {
        isReplaying = !isReplaying
    }

    var sortedByStepBoard by mutableStateOf(
        listOf<GobangPointEntityPost>()
    )
        private set

    fun updateSortedByStepBoard(new: List<GobangPointEntityPost>) {
        sortedByStepBoard = new
    }

    var maxStep by mutableStateOf(0)
        private set

    fun updateMaxStep(new: Int) {
        maxStep = new
    }
}
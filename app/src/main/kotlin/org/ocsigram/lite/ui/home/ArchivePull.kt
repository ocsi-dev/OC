package org.ocsigram.lite.ui.home

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput

class ArchivePullState(private val thresholdPx: Float, private val onRevealed: () -> Unit) {
    var revealed by mutableStateOf(false)
        private set
    private var armed = false
    private var pulled = 0f

    fun hide() { revealed = false }

    fun start(atTop: Boolean) { armed = atTop; pulled = 0f }

    val connection = object : NestedScrollConnection {
        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
            if (armed && !revealed && source == NestedScrollSource.UserInput && available.y > 0f) {
                pulled += available.y
                if (pulled >= thresholdPx) {
                    revealed = true
                    armed = false
                    onRevealed()
                }
            }
            return Offset.Zero
        }
    }
}

fun Modifier.archivePull(state: ArchivePullState, list: LazyListState): Modifier =
    this
        .pointerInput(state, list) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                state.start(atTop = !list.canScrollBackward)
            }
        }
        .nestedScroll(state.connection)

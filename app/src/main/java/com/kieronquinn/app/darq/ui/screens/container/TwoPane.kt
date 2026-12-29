package com.kieronquinn.app.darq.ui.screens.container

// NOTE: Only tablets and open foldables get two panes, a phone turned sideways is too short for them.
fun usesTwoPanes(smallestWidthDp: Int, widthDp: Int): Boolean = smallestWidthDp >= 600 && widthDp >= 840

fun listPaneWidthDp(widthDp: Int): Float = (widthDp * 0.4f).coerceIn(340f, 420f)

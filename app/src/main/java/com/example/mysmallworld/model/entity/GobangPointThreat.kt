package com.example.mysmallworld.model.entity

/**
 * 五子棋单点威胁类
 *
 */
data class GobangPointThreat(
    val x: Int,
    val y: Int,
    var threatDefense: Int = 0,
    var threatAttack: Int = 0,
    var score: Int = 0
)

package com.example.mysmallworld.model.entity

import android.graphics.ColorSpace
import androidx.compose.ui.geometry.Offset
import com.google.gson.annotations.SerializedName

/**
 * 五子棋格点类
 *
 * @property status 0表示未落子，1表示黑子，2表示白子
 */
class GobangPointEntity(
    val x: Int,
    val y: Int,
    var status: Int = 0,
    var step: Int = 0,
    var offset: Offset = Offset(0f,0f)
): Cloneable {
    public override fun clone(): GobangPointEntity {
        return try {
            return super.clone() as GobangPointEntity
        } catch (e: CloneNotSupportedException) {
            GobangPointEntity(0, 0)
        }
    }
}

class GobangPointEntityPost(
    @SerializedName("x") val x: Int,
    @SerializedName("y") val y: Int,
    @SerializedName("status") val status: Int,
    @SerializedName("step") val step: Int
)

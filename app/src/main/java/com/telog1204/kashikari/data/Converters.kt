package com.telog1204.kashikari.data

import androidx.room.TypeConverter
import com.telog1204.kashikari.domain.PresetColor
import com.telog1204.kashikari.domain.PresetIcon
import com.telog1204.kashikari.domain.RecordType

/** 列挙型は名前（文字列）で保存する。 */
class Converters {
    @TypeConverter
    fun recordTypeToString(value: RecordType): String = value.name

    @TypeConverter
    fun stringToRecordType(value: String): RecordType = RecordType.valueOf(value)

    @TypeConverter
    fun presetColorToString(value: PresetColor): String = value.name

    @TypeConverter
    fun stringToPresetColor(value: String): PresetColor = PresetColor.valueOf(value)

    @TypeConverter
    fun presetIconToString(value: PresetIcon): String = value.name

    @TypeConverter
    fun stringToPresetIcon(value: String): PresetIcon = PresetIcon.valueOf(value)
}

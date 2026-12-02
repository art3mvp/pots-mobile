package dev.pots.mobile.data.repository

import dev.pots.mobile.data.DeviceStorage
import okio.FileSystem
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/** Every test gets its own file, because a file may only be opened by one store. */
@OptIn(ExperimentalUuidApi::class)
internal fun newStorage(): DeviceStorage {
    val file = FileSystem.SYSTEM_TEMPORARY_DIRECTORY / "pots-${Uuid.random()}.preferences_pb"
    return DeviceStorage(file.toString())
}

package com.acpdk.mycheckcar.backup

public interface FilePicker {
    public suspend fun open(mimeTypes: List<String>): ByteArray?
}

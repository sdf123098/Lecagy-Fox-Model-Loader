package com.elfmcys.yesstevemodel.client;

import net.minecraft.util.text.ITextComponent;
import org.jetbrains.annotations.Nullable;

public class ExportResult {

    private final boolean success;

    @Nullable
    private final ITextComponent message;

    private final String filePath;

    private final String fileName;

    private final int fileSize;

    public ExportResult(boolean success, @Nullable ITextComponent message, String filePath, String fileName, int fileSize) {
        this.success = success;
        this.message = message;
        this.filePath = filePath;
        this.fileName = fileName;
        this.fileSize = fileSize;
    }

    public boolean isSuccess() {
        return this.success;
    }

    @Nullable
    public ITextComponent getMessage() {
        return this.message;
    }

    public String getFilePath() {
        return this.filePath;
    }

    public String getFileName() {
        return this.fileName;
    }

    public int getFileSize() {
        return this.fileSize;
    }
}
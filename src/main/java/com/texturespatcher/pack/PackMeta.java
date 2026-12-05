package com.texturespatcher.pack;

// parsing result of {@code textures_patcher} in pack.mcmeta

public final class PackMeta {

    public final boolean enableTexturesPatcherBlocks;
    public final boolean enableSeparateForestryCircuitBoardTextures;
    public final boolean enableSeparateForestryElectronTubeTextures;

    public final boolean enableSeparateForestryHoneyDropTextures;

    public final boolean enableSeparateSpawnEggTextures;

    public final boolean enableSeparateGTCopperItemTextures;

    public final boolean enableSpecialBlockInventoryTextures;

    public final boolean enableSeparateEnchantedBookTextures;

    public PackMeta(boolean enableTexturesPatcherBlocks, boolean enableSeparateForestryCircuitBoardTextures,
        boolean enableSeparateForestryElectronTubeTextures, boolean enableSeparateForestryHoneyDropTextures,
        boolean enableSeparateSpawnEggTextures, boolean enableSeparateGTCopperItemTextures,
        boolean enableSpecialBlockInventoryTextures, boolean enableSeparateEnchantedBookTextures) {
        this.enableTexturesPatcherBlocks = enableTexturesPatcherBlocks;
        this.enableSeparateForestryCircuitBoardTextures = enableSeparateForestryCircuitBoardTextures;
        this.enableSeparateForestryElectronTubeTextures = enableSeparateForestryElectronTubeTextures;
        this.enableSeparateForestryHoneyDropTextures = enableSeparateForestryHoneyDropTextures;
        this.enableSeparateSpawnEggTextures = enableSeparateSpawnEggTextures;
        this.enableSeparateGTCopperItemTextures = enableSeparateGTCopperItemTextures;
        this.enableSpecialBlockInventoryTextures = enableSpecialBlockInventoryTextures;
        this.enableSeparateEnchantedBookTextures = enableSeparateEnchantedBookTextures;
    }

    // no flag is turned on
    public boolean isEmpty() {
        return !this.enableTexturesPatcherBlocks && !this.enableSeparateForestryCircuitBoardTextures
            && !this.enableSeparateForestryElectronTubeTextures
            && !this.enableSeparateForestryHoneyDropTextures
            && !this.enableSeparateSpawnEggTextures
            && !this.enableSeparateGTCopperItemTextures
            && !this.enableSpecialBlockInventoryTextures
            && !this.enableSeparateEnchantedBookTextures;
    }

    @Override
    public String toString() {
        return "PackMeta{enableTexturesPatcherBlocks=" + this.enableTexturesPatcherBlocks
            + ", enableSeparateForestryCircuitBoardTextures=" + this.enableSeparateForestryCircuitBoardTextures
            + ", enableSeparateForestryElectronTubeTextures=" + this.enableSeparateForestryElectronTubeTextures
            + ", enableSeparateForestryHoneyDropTextures=" + this.enableSeparateForestryHoneyDropTextures
            + ", enableSeparateSpawnEggTextures=" + this.enableSeparateSpawnEggTextures
            + ", enableSeparateGTCopperItemTextures=" + this.enableSeparateGTCopperItemTextures
            + ", enableSpecialBlockInventoryTextures=" + this.enableSpecialBlockInventoryTextures
            + ", enableSeparateEnchantedBookTextures=" + this.enableSeparateEnchantedBookTextures
            + '}';
    }
}

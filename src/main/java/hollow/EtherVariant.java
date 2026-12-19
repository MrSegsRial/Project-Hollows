package hollow;

public enum EtherVariant {
    IRRADIANT, INVERTO, PETRA, CACOPHONY, MIASMA, NILAK, BLACK_DEATH;

    int chance(Matter.Kind material) { return material.value(HollowConfig.chancePercent); }
    public int fogColor() { return 0x806cc8; }
}

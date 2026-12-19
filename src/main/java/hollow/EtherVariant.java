package hollow;

public enum EtherVariant {
    IRRADIANT, INVERTO, PETRA, CACOPHONY, MIASMA, NILAK, BLACK_DEATH;

    int chance(Matter.Kind material) { return material.value(HollowConfig.chancePercent); }
    public int fogColor() { return new int[]{0x988043,0x485782,0x675283,0x327a85,0x638146,0x619cc6,0x632333}[ordinal()]; }
}

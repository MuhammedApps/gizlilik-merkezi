package org.gizlilikmerkezi.core;

/** Bir kontrolün durumu. UNKNOWN: ölçülemedi (kesin sonuç gibi sunulmaz). */
public enum Status {
    OK("İyi"), INFO("Bilgi"), WARN("Dikkat"), FAIL("Risk"), UNKNOWN("Ölçülemedi");

    public final String label;

    Status(String label) {
        this.label = label;
    }
}

package org.example.DTO;

import org.example.model.MensajeAdmin;
import java.util.List;

public class AvisosPaginadosDTO {
    private List<MensajeAdmin> avisos;
    private int page;
    private int size;
    private int totalAvisos;
    private int totalPages;
    private boolean hasNext;
    private boolean hasPrevious;

    public AvisosPaginadosDTO(List<MensajeAdmin> avisos, int page, int size, int totalAvisos) {
        this.avisos = avisos;
        this.page = page;
        this.size = size;
        this.totalAvisos = totalAvisos;
        this.totalPages = (int) Math.ceil((double) totalAvisos / size);
        this.hasNext = page < totalPages;
        this.hasPrevious = page > 1;
    }

    public List<MensajeAdmin> getAvisos() {
        return avisos;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public int getTotalAvisos() {
        return totalAvisos;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public boolean isHasNext() {
        return hasNext;
    }

    public boolean isHasPrevious() {
        return hasPrevious;
    }
}

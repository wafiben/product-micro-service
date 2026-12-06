package org.example.productmanagment.application.port.in.query;

public class PaginationQuery {
    private int page;
    private int size;

    public PaginationQuery() {
    }

    public PaginationQuery(int page,
                           int size) {
        this.page = page;
        this.size = size;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }
}

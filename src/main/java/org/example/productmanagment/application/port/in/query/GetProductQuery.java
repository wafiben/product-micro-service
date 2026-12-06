package org.example.productmanagment.application.port.in.query;

public class GetProductQuery extends PaginationQuery {
    public GetProductQuery(int page,
                           int size) {
        super(page, size);
    }
}

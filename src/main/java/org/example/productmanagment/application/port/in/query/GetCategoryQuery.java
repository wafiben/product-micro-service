package org.example.productmanagment.application.port.in.query;

public class GetCategoryQuery extends PaginationQuery {
    private String id;

    private String name;

    public GetCategoryQuery(String id,
                            String name,
                            int page,
                            int size) {
        super(page, size);
        this.id = id;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
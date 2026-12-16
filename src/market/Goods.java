package market;

import java.math.BigDecimal;

public final class Goods {
    private final String id;
    private final String name;
    private final BigDecimal price;
    private final String category;
    private final String description;
    private final String sellerUsername;

    public Goods(String id, String name, BigDecimal price, String category,
                 String description, String sellerUsername) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.category = category;
        this.description = description == null ? "" : description;
        this.sellerUsername = sellerUsername;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public String getSellerUsername() {
        return sellerUsername;
    }
}

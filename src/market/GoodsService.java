package market;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public class GoodsService {
    public static final String ALL_CATEGORIES = "全部";
    public static final List<String> CATEGORIES = Collections.unmodifiableList(
            Arrays.asList("教材书籍", "数码电子", "生活用品", "其他"));

    public interface Store {
        List<Goods> readGoods() throws IOException;

        void appendGoods(Goods goods) throws IOException;
    }

    private final Store store;

    public GoodsService(Store store) {
        this.store = Objects.requireNonNull(store);
    }

    public Goods publish(String name, String priceText, String category,
                         String description, String sellerUsername) throws IOException {
        String goodsName = requireText(name, "商品名称");
        String price = priceText == null ? "" : priceText.trim();
        if (!price.matches("[0-9]+(\\.[0-9]{1,2})?")) {
            throw new IllegalArgumentException("请输入大于或等于 0 的价格，最多两位小数");
        }

        String goodsCategory = category == null ? "" : category.trim();
        if (!CATEGORIES.contains(goodsCategory)) {
            throw new IllegalArgumentException("请选择商品分类");
        }

        String goodsDescription = cleanText(description, "商品描述");
        String seller = requireText(sellerUsername, "发布人用户名");
        Goods goods = new Goods(UUID.randomUUID().toString(), goodsName,
                new BigDecimal(price).setScale(2), goodsCategory, goodsDescription, seller);
        store.appendGoods(goods);
        return goods;
    }

    public List<Goods> search(String keyword, String category) throws IOException {
        String query = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        String filter = category == null ? "" : category.trim();
        boolean allCategories = filter.isEmpty() || ALL_CATEGORIES.equals(filter);
        List<Goods> results = new ArrayList<>();
        for (Goods goods : store.readGoods()) {
            if (!allCategories && !filter.equals(goods.getCategory())) {
                continue;
            }
            if (query.isEmpty()
                    || goods.getName().toLowerCase(Locale.ROOT).contains(query)
                    || goods.getDescription().toLowerCase(Locale.ROOT).contains(query)) {
                results.add(goods);
            }
        }
        return results;
    }

    private static String requireText(String value, String field) {
        String text = cleanText(value, field);
        if (text.isEmpty()) {
            throw new IllegalArgumentException(field + "不能为空");
        }
        return text;
    }

    private static String cleanText(String value, String field) {
        if (value == null) {
            return "";
        }
        if (value.indexOf('|') >= 0 || value.indexOf('\r') >= 0 || value.indexOf('\n') >= 0) {
            throw new IllegalArgumentException(field + "不能包含竖线或换行");
        }
        return value.trim();
    }
}

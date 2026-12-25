package market;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品文件的临时联调适配器。
 *
 * 组员3的 GoodsService 使用 Store 接口读写商品；组员1后续可以让 TxtStore
 * 直接实现该接口。在该接口完成前，这个类先把 TxtStore 的静态文件方法和
 * GoodsService.Store 接起来，方便组员2的界面单独运行和联调。
 */
public class TxtGoodsStore implements GoodsService.Store {
    @Override
    public List<Goods> readGoods() throws IOException {
        List<Goods> goodsList = new ArrayList<>();
        List<String> lines = TxtStore.readLines(TxtStore.GOODS_FILE);
        for (String line : lines) {
            String[] fields = TxtStore.split(line);
            if (fields.length != 6) {
                throw new IOException("商品数据格式错误：" + line);
            }
            try {
                goodsList.add(new Goods(fields[0], fields[1], new BigDecimal(fields[2]),
                        fields[3], fields[4], fields[5]));
            } catch (NumberFormatException ex) {
                throw new IOException("商品价格格式错误：" + line, ex);
            }
        }
        return goodsList;
    }

    @Override
    public void appendGoods(Goods goods) throws IOException {
        String line = TxtStore.join(
                goods.getId(),
                goods.getName(),
                goods.getPrice().setScale(2).toPlainString(),
                goods.getCategory(),
                goods.getDescription(),
                goods.getSellerUsername());
        TxtStore.appendLine(TxtStore.GOODS_FILE, line);
    }
}

package market;

import javax.swing.table.AbstractTableModel;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 商品列表的表格数据模型（组员2负责）。
 */
public class GoodsTableModel extends AbstractTableModel {
    private static final long serialVersionUID = 1L;

    private static final String[] COLUMNS = {
            "商品名称", "价格（元）", "分类", "卖家"
    };

    private List<Goods> goods = Collections.emptyList();

    public void setGoods(List<Goods> goods) {
        this.goods = goods == null
                ? Collections.<Goods>emptyList()
                : new ArrayList<>(goods);
        fireTableDataChanged();
    }

    public Goods getGoodsAt(int row) {
        return goods.get(row);
    }

    public int indexOfId(String id) {
        if (id == null) {
            return -1;
        }
        for (int i = 0; i < goods.size(); i++) {
            if (id.equals(goods.get(i).getId())) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public int getRowCount() {
        return goods.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return columnIndex == 1 ? BigDecimal.class : String.class;
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Goods item = goods.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return item.getName();
            case 1:
                return item.getPrice();
            case 2:
                return item.getCategory();
            case 3:
                return item.getSellerUsername();
            default:
                return "";
        }
    }
}

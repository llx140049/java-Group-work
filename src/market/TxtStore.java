package market;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

// 文件读写：data 下两个 txt 的读、写、追加都在这里，一行一条记录，字段用 | 隔开
public class TxtStore {

    // 两个数据文件的位置，换目录只改这里
    public static final File USER_FILE = new File("data/users.txt");
    public static final File GOODS_FILE = new File("data/goods.txt");

    // 商品分类，界面下拉框直接用，其中“全部”只用于筛选，不写进文件
    public static final String[] CATEGORIES = {"全部", "教材书籍", "数码电子", "生活用品", "其他"};

    private static final Pattern SEPARATOR = Pattern.compile("\\|");

    private TxtStore() {
    }

    // 文件或目录不存在就创建，建出来是空文件，第一行直接写记录，不写表头
    public static synchronized void ensure(File file, String header) {
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs()) {
                throw new IOException("无法创建目录: " + parent.getAbsolutePath());
            }
            if (!file.exists()) {
                List<String> first = header == null ? new ArrayList<>() : Collections.singletonList(header);
                Files.write(file.toPath(), first, StandardCharsets.UTF_8, StandardOpenOption.CREATE);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("创建数据文件失败: " + file.getAbsolutePath(), e);
        }
    }

    // 读全部有效行，空行和 # 注释行跳过
    public static synchronized List<String> readLines(File file) {
        ensure(file, null);
        List<String> result = new ArrayList<>();
        try {
            for (String raw : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8)) {
                String line = raw.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                result.add(line);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("读取数据文件失败: " + file.getAbsolutePath(), e);
        }
        return result;
    }

    // 整表覆盖写，先写 .tmp 再替换，中途出错不会毁掉原数据
    public static synchronized void writeLines(File file, List<String> lines) {
        Path target = file.toPath();
        Path tmp = target.resolveSibling(file.getName() + ".tmp");
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            Files.write(tmp, new ArrayList<>(lines), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            try {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("写入数据文件失败: " + file.getAbsolutePath(), e);
        }
    }

    // 末尾追加一行，新增数据时用
    public static synchronized void appendLine(File file, String line) {
        ensure(file, null);
        try {
            Files.write(file.toPath(), (line + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException("追加数据失败: " + file.getAbsolutePath(), e);
        }
    }

    // 若干字段拼成一条记录，null 当空串
    public static String join(String... fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                sb.append('|');
            }
            sb.append(fields[i] == null ? "" : fields[i]);
        }
        return sb.toString();
    }

    // 一条记录拆成字段数组，每段去首尾空格
    public static String[] split(String line) {
        String[] parts = SEPARATOR.split(line, -1);
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
        }
        return parts;
    }

    public static int toInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public static double toDouble(String value, double defaultValue) {
        try {
            return Double.parseDouble(value.trim());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    // 价格统一两位小数
    public static String price(double value) {
        return String.format("%.2f", value);
    }

    // 商品编号，发布一条新商品时生成
    public static String newId() {
        return UUID.randomUUID().toString();
    }

    // 当前时间，yyyy-MM-dd HH:mm:ss
    public static String now() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }
}

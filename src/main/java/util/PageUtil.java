package util;

public class PageUtil {
    private PageUtil() {}

    public static int parsePageNo(String pageNoStr) {
        try {
            int p = Integer.parseInt(pageNoStr);
            return p <= 0 ? 1 : p;
        } catch (Exception e) {
            return 1;
        }
    }

    public static int parsePageSize(String pageSizeStr, int defaultSize) {
        try {
            int s = Integer.parseInt(pageSizeStr);
            if (s <= 0) return defaultSize;
            if (s > 100) return 100;
            return s;
        } catch (Exception e) {
            return defaultSize;
        }
    }

    public static int calcOffset(int pageNo, int pageSize) {
        return (pageNo - 1) * pageSize;
    }
}


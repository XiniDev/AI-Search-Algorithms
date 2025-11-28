package algorithms;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;

/**
 * Utility class for formatting for print.
 */
public final class SearchUtils {
    private SearchUtils() {}

    /**
     * Formats a collection of items.
     * Sort using comparator if not null.
     * Map elements with label function before displaying.
     * Wraps each label in brackets and joins the whole thing to string.
     *
     * @param <T>           the type of elements.
     * @param items         the collection of items to format.
     * @param comparator    the comparator to sort the items.
     * @param labelFunc     the function to map each item to a string label.
     * @return              a formatted string output.
     */
    public static <T> String format(Collection<T> items,
                                    Comparator<T> comparator,
                                    Function<T,String> labelFunc) {
        if (items.isEmpty()) return "";
        List<T> list = new ArrayList<>(items);
        if (comparator != null) list.sort(comparator);
        StringBuilder sb = new StringBuilder("[");
        Iterator<T> it = list.iterator();
        while (it.hasNext()) {
            sb.append("(")
              .append(labelFunc.apply(it.next()))
              .append(")");
            if (it.hasNext()) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Formats a collection of items.
     * Sort using comparator if not null.
     * Map elements with label function before displaying.
     * Map elements with metric function for cost.
     * Wraps each label in brackets and joins the whole thing to string.
     *
     * @param <T>           the type of elements.
     * @param items         the collection of items to format.
     * @param comparator    the comparator to sort the items.
     * @param labelFunc     the function to map each item to a string label.
     * @param metricFunc    the function to map each item to a metric value.
     * @return              a formatted string output.
     */
    public static <T> String formatWithMetric(
        Collection<T> items,
        Comparator<T> comparator,
        Function<T,String> labelFunc,
        Function<T,Double> metricFunc
    ) {
        if (items.isEmpty()) return "";
        List<T> list = new ArrayList<>(items);
        list.sort(comparator);
        StringBuilder sb = new StringBuilder("[");
        Iterator<T> it = list.iterator();
        while (it.hasNext()) {
            T el = it.next();
            sb.append("(")
              .append(labelFunc.apply(el))
              .append(")")
              .append(String.format("%.3f", metricFunc.apply(el)));
            if (it.hasNext()) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }
}

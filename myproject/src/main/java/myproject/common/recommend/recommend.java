package myproject.common.recommend;

import org.apache.commons.compress.utils.Lists;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class recommend {
	public static List<Long> ItemCFRecommend(Long itemId, List<RelateDTO> list) {
		Map<Long, List<RelateDTO>> itemMap = list.stream().collect(Collectors.groupingBy(RelateDTO::getItemId));
		Map<Long, Double> itemDisMap = computeNeighbor(itemId, itemMap, 1);
		double maxValue = Collections.max(itemDisMap.values());
		return itemDisMap.entrySet().stream().filter(e -> e.getValue() == maxValue).map(Map.Entry::getKey).collect(Collectors.toList());
	}

	public static List<Long> UserCFRecommend(Long userId, List<RelateDTO> list) {
		Map<Long, List<RelateDTO>> userMap = list.stream().collect(Collectors.groupingBy(RelateDTO::getUseId));
		Map<Long, Double> userDisMap = computeNeighbor(userId, userMap, 0);
		double maxValue = Collections.max(userDisMap.values());
		Set<Long> userIds = userDisMap.entrySet().stream().filter(e -> e.getValue() == maxValue).map(Map.Entry::getKey).collect(Collectors.toSet());
		Long nearestUserId = userIds.stream().findAny().orElse(null);
		if (nearestUserId == null) {
			return Collections.emptyList();
		}
		List<Long> neighborItems = userMap.get(nearestUserId).stream().map(RelateDTO::getItemId).collect(Collectors.toList());
		List<Long> userItems = userMap.get(userId).stream().map(RelateDTO::getItemId).collect(Collectors.toList());
		neighborItems.removeAll(userItems);
		return neighborItems;
	}

	public static Map<Long, Double> computeNeighbor(Long key, Map<Long, List<RelateDTO>> map, int type) {
		Map<Long, Double> distMap = new TreeMap<>();
		List<RelateDTO> userItems = map.get(key);
		map.forEach((k, v) -> {
			if (!k.equals(key)) {
				double coefficient = relateDist(v, userItems, type);
				distMap.put(k, coefficient);
			}
		});
		return distMap;
	}

	private static double relateDist(List<RelateDTO> xList, List<RelateDTO> yList, int type) {
		List<Double> xs = Lists.newArrayList();
		List<Double> ys = Lists.newArrayList();
		xList.forEach(x -> {
			yList.forEach(y -> {
				if (type == 0) {
					if (x.getItemId().equals(y.getItemId())) {
						xs.add(x.getIndex());
						ys.add(y.getIndex());
					}
				} else {
					if (x.getUseId().equals(y.getUseId())) {
						xs.add(x.getIndex());
						ys.add(y.getIndex());
					}
				}
			});
		});
		return getRelate(xs, ys);
	}

	public static double getRelate(List<Double> xs, List<Double> ys) {
		int n = xs.size();
		if (n < 2) {
			return 0D;
		}
		double Ex = xs.stream().mapToDouble(x -> x).sum();
		double Ey = ys.stream().mapToDouble(y -> y).sum();
		double Ex2 = xs.stream().mapToDouble(x -> Math.pow(x, 2)).sum();
		double Ey2 = ys.stream().mapToDouble(y -> Math.pow(y, 2)).sum();
		double Exy = IntStream.range(0, n).mapToDouble(i -> xs.get(i) * ys.get(i)).sum();
		double numerator = Exy - Ex * Ey / n;
		double denominator = Math.sqrt((Ex2 - Math.pow(Ex, 2) / n) * (Ey2 - Math.pow(Ey, 2) / n));
		if (denominator == 0) {
			return 0D;
		}
		return numerator / denominator;
	}
}

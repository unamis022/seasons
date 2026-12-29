package com.mccalendar;

/** Date rules. Plain Java, no Minecraft code. Every year has 365 days (no leap years). */
public final class GameCalendar {
	private static final String[] MONTHS = {"January", "February", "March", "April", "May", "June",
			"July", "August", "September", "October", "November", "December"};
	private static final int[] LENGTHS = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
	/** December 1st is day 334 of a year, counting January 1st as day 0. */
	private static final int START_DAY_OF_YEAR = 334;

	public enum Season { WINTER, SPRING, SUMMER, AUTUMN }

	/** year uses 0 for 1 BC and 1 for AD 1. month is 1-12. */
	public record Date(int year, int month, int day) {
		public String text() {
			String era = year <= 0 ? (1 - year) + " BC" : "AD " + year;
			return MONTHS[month - 1] + " " + day + ", " + era;
		}

		public Season season() {
			int md = month * 100 + day;
			if (md >= 1221 || md <= 320) return Season.WINTER;
			if (md <= 531) return md >= 321 ? Season.SPRING : Season.WINTER;
			if (md <= 831) return Season.SUMMER;
			return Season.AUTUMN; // Sept 1 to Dec 20
		}
	}

	/** Days since the world began. The date changes at midnight (tick 18000 of a Minecraft day). */
	public static long dayNumber(long clockTicks) {
		return Math.floorDiv(clockTicks + 6000L, 24000L);
	}

	public static Date date(long dayNumber) {
		long total = dayNumber + START_DAY_OF_YEAR;
		int year = (int) Math.floorDiv(total, 365L);
		int rest = (int) Math.floorMod(total, 365L);
		int month = 0;
		while (rest >= LENGTHS[month]) rest -= LENGTHS[month++];
		return new Date(year, month + 1, rest + 1);
	}

	/** About 6 in 10 winter days are blizzard days. December 21st always is. */
	public static boolean isBlizzard(long dayNumber) {
		Date d = date(dayNumber);
		if (d.season() != Season.WINTER) return false;
		if (d.month() == 12 && d.day() == 21) return true;
		long h = dayNumber * 0x9E3779B97F4A7C15L;
		return Math.floorMod(h >>> 32, 10L) < 6;
	}
}

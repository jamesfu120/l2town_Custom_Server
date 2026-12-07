package custom.ScratchCard;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;

public class ScratchCard extends Script
{
	// 全服彩票管理員 NPC ID
	private static final int[] LOTTERY_MANAGERS =
	{
		30990, 30991, 30992, 30993, 30994
	};

	// 購買價格：10 慶典金幣
	private static final int COST_ITEM_ID = 6393; // 慶典金幣
	private static final long COST_COUNT = 10L;

	// 中獎獎品：太陽粒 x5 (若有其他道具 ID 可直接修改此處)
	private static final int REWARD_ITEM_ID = 10548; // 太陽石/太陽粒
	private static final long REWARD_COUNT = 5L;

	// 未中獎安慰獎：天幣 30,000
	private static final int CONSOLATION_ITEM_ID = 57; // 天幣
	private static final long CONSOLATION_COUNT = 30000L;

	// 中獎機率設定 (百分比，例如 35 代表 35% 機率出現連線大獎)
	private static final int WIN_CHANCE_PERCENT = 35;

	// 九宮格圖案與連線組合
	private static final String[] SYMBOLS =
	{
		"💎", "👑", "🔥", "🍀"
	};
	private static final int[][] WIN_LINES =
	{
		{0, 1, 2}, {3, 4, 5}, {6, 7, 8}, // 橫線
		{0, 3, 6}, {1, 4, 7}, {2, 5, 8}, // 直線
		{0, 4, 8}, {2, 4, 6}             // 斜線
	};

	private static class CardSession
	{
		final int[] grid = new int[9];
		final boolean[] revealed = new boolean[9];
		final boolean isWin;
		boolean claimed = false;

		CardSession(boolean win)
		{
			this.isWin = win;
			generateGrid();
		}

		private void generateGrid()
		{
			if (isWin)
			{
				final int[] line = WIN_LINES[Rnd.get(WIN_LINES.length)];
				final int winSymbol = Rnd.get(SYMBOLS.length);
				for (int i = 0; i < 9; i++)
				{
					grid[i] = Rnd.get(SYMBOLS.length);
				}
				for (int idx : line)
				{
					grid[idx] = winSymbol;
				}
			}
			else
			{
				boolean hasLine;
				do
				{
					for (int i = 0; i < 9; i++)
					{
						grid[i] = Rnd.get(SYMBOLS.length);
					}
					hasLine = false;
					for (int[] line : WIN_LINES)
					{
						if ((grid[line[0]] == grid[line[1]]) && (grid[line[1]] == grid[line[2]]))
						{
							hasLine = true;
							break;
						}
					}
				}
				while (hasLine);
			}
		}

		boolean isAllRevealed()
		{
			for (boolean b : revealed)
			{
				if (!b)
				{
					return false;
				}
			}
			return true;
		}
	}

	private static final Map<Integer, CardSession> SESSIONS = new ConcurrentHashMap<>();

	public ScratchCard()
	{
		addStartNpc(LOTTERY_MANAGERS);
		addFirstTalkId(LOTTERY_MANAGERS);
		addTalkId(LOTTERY_MANAGERS);
	}

	// 檢查是否為開放時間：星期一、三、五 中午 12:00 ~ 晚上 23:59
	private static boolean isEventOpen()
	{
		final LocalDateTime now = LocalDateTime.now();
		final DayOfWeek day = now.getDayOfWeek();
		final boolean validDay = (day == DayOfWeek.MONDAY) || (day == DayOfWeek.WEDNESDAY) || (day == DayOfWeek.FRIDAY);
		final int hour = now.getHour(); // 12 ~ 23 代表 12:00:00 ~ 23:59:59
		return validDay && (hour >= 12) && (hour <= 23);
	}

	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		showMenu(npc, player, null);
		return null;
	}

	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equals("buy_card"))
		{
			if (!isEventOpen())
			{
				showMenu(npc, player, "<font color=\"FF3333\">目前非活動時間！僅限每週一、三、五 12:00～23:59 開放購買。</font>");
				return null;
			}

			final CardSession old = SESSIONS.get(player.getObjectId());
			if ((old != null) && !old.claimed)
			{
				showMenu(npc, player, "<font color=\"FFCC00\">您還有一張未刮完的刮刮樂，請先刮完喔！</font>");
				return null;
			}

			if (getQuestItemsCount(player, COST_ITEM_ID) < COST_COUNT)
			{
				showMenu(npc, player, "<font color=\"FF3333\">慶典金幣不足！每次購買需要 10 個慶典金幣。</font>");
				return null;
			}

			takeItems(player, COST_ITEM_ID, COST_COUNT);
			final boolean win = Rnd.get(100) < WIN_CHANCE_PERCENT;
			SESSIONS.put(player.getObjectId(), new CardSession(win));
			showMenu(npc, player, "<font color=\"00FF00\">購買成功！請點擊下方九宮格開始刮獎！</font>");
		}
		else if (event.startsWith("scratch_"))
		{
			final CardSession session = SESSIONS.get(player.getObjectId());
			if ((session == null) || session.claimed)
			{
				showMenu(npc, player, null);
				return null;
			}

			final int idx = Integer.parseInt(event.substring(8));
			if ((idx >= 0) && (idx < 9))
			{
				session.revealed[idx] = true;
			}
			checkAndRender(npc, player, session);
		}
		else if (event.equals("scratch_all"))
		{
			final CardSession session = SESSIONS.get(player.getObjectId());
			if ((session == null) || session.claimed)
			{
				showMenu(npc, player, null);
				return null;
			}

			for (int i = 0; i < 9; i++)
			{
				session.revealed[i] = true;
			}
			checkAndRender(npc, player, session);
		}
		return null;
	}

	private void checkAndRender(Npc npc, Player player, CardSession session)
	{
		String notice = null;
		if (session.isAllRevealed() && !session.claimed)
		{
			session.claimed = true;
			if (session.isWin)
			{
				giveItems(player, REWARD_ITEM_ID, REWARD_COUNT);
				notice = "<font color=\"00FF00\">★ 恭喜連線中獎！獲得【太陽粒 x5】！ ★</font>";
				World.broadcastToAllOnlinePlayers("【幸運刮刮樂】恭喜玩家「" + player.getName() + "」刮出三連線大獎，獲得太陽粒 x5！", true);
			}
			else
			{
				giveItems(player, CONSOLATION_ITEM_ID, CONSOLATION_COUNT);
				notice = "<font color=\"FFCC00\">差一點點就連線了！獲得安慰獎【天幣 30,000】！</font>";
			}
		}
		showMenu(npc, player, notice);
	}

	private void showMenu(Npc npc, Player player, String statusMsg)
	{
		final String prefix = "bypass -h npc_" + npc.getObjectId() + "_Script ScratchCard ";
		final CardSession session = SESSIONS.get(player.getObjectId());
		final boolean open = isEventOpen();
		final StringBuilder sb = new StringBuilder();
		sb.append("<html><body><title>幸運九宮格刮刮樂</title>");
		sb.append("<center><font color=\"LEVEL\">★ 幸運 3x3 九宮格刮刮樂 ★</font><br>");
		sb.append("開放時間：<font color=\"00CCFF\">每週一、三、五 12:00 ~ 23:59</font><br>");
		sb.append("單張售價：<font color=\"FFCC00\">慶典金幣 x10</font><br>");
		sb.append("連線大獎：<font color=\"00FF00\">太陽粒 x5</font> ｜ 未中獎：<font color=\"CCCCCC\">天幣 30,000</font><br>");
		if (statusMsg != null)
		{
			sb.append("<br>").append(statusMsg).append("<br>");
		}
		sb.append("<br>");

		if ((session == null) || session.claimed)
		{
			if (session != null)
			{
				renderGridTable(sb, prefix, session, false);
				sb.append("<br>");
			}
			if (open)
			{
				sb.append("<Button ALIGN=LEFT ICON=\"NORMAL\" action=\"").append(prefix).append("buy_card\">購買一張刮刮樂 (10慶典金幣)</Button>");
			}
			else
			{
				sb.append("<font color=\"FF5555\">【目前休息中】請於週一、三、五 中午12點後來試手氣！</font>");
			}
		}
		else
		{
			renderGridTable(sb, prefix, session, true);
			sb.append("<br><Button ALIGN=LEFT ICON=\"NORMAL\" action=\"").append(prefix).append("scratch_all\">一鍵全部刮開</Button>");
		}

		sb.append("</center></body></html>");
		final NpcHtmlMessage html = new NpcHtmlMessage(npc.getObjectId());
		html.setHtml(sb.toString());
		player.sendPacket(html);
	}

	private void renderGridTable(StringBuilder sb, String prefix, CardSession session, boolean clickable)
	{
		sb.append("<table border=1 cellpadding=6 cellspacing=4 bgcolor=\"111111\">");
		for (int row = 0; row < 3; row++)
		{
			sb.append("<tr>");
			for (int col = 0; col < 3; col++)
			{
				final int idx = (row * 3) + col;
				sb.append("<td width=72 height=42 align=center>");
				if (session.revealed[idx])
				{
					sb.append("<font color=\"LEVEL\">").append(SYMBOLS[session.grid[idx]]).append("</font>");
				}
				else if (clickable)
				{
					sb.append("<a action=\"").append(prefix).append("scratch_").append(idx).append("\">【？刮開】</a>");
				}
				else
				{
					sb.append("？");
				}
				sb.append("</td>");
			}
			sb.append("</tr>");
		}
		sb.append("</table>");
	}

	public static void main(String[] args)
	{
		new ScratchCard();
	}
}

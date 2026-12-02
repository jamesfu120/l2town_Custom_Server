package custom.GrandBossHub;

import java.util.LinkedHashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.managers.GrandBossManager;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;

public class GrandBossHub extends Script
{
	private static final int NPC_ID = 31860; // 活動貓（避開被文字活動佔用的 31228）
	private static final int FESTIVAL_ADENA = 6393; // 慶典金幣
	private static final int ADENA = 57; // 天幣
	private static final int COST_FA = 50; // 慶典金幣 50
	private static final long COST_ADENA = 2000000L; // 天幣 200 萬

	private static class BossEntry
	{
		final int category; // 1:野外史詩巨龍與帝王, 2:經典中階野外首領, 3:高階即時副本首領
		final String name;
		final int bossId;
		final int instanceId; // 0 = 野外傳送, >0 = 一鍵直接進入副本ID
		final Location entranceLoc;
		final int itemId;
		final String itemName;

		BossEntry(int category, String name, int bossId, int instanceId, Location entranceLoc, int itemId, String itemName)
		{
			this.category = category;
			this.name = name;
			this.bossId = bossId;
			this.instanceId = instanceId;
			this.entranceLoc = entranceLoc;
			this.itemId = itemId;
			this.itemName = itemName;
		}
	}

	private static final Map<String, BossEntry> BOSSES = new LinkedHashMap<>();
	static
	{
		// ==================== 分頁 1：野外史詩巨龍與帝王 (10隻) ====================
		BOSSES.put("baium", new BossEntry(1, "巴溫 (Baium)", 29020, 0, new Location(115213, 16623, 10080), 4295, "染血的布"));
		BOSSES.put("antharas", new BossEntry(1, "地龍安塔瑞斯", 29068, 0, new Location(154560, 121132, -3808), 3865, "傳送石"));
		BOSSES.put("valakas", new BossEntry(1, "火龍巴拉卡斯", 29028, 0, new Location(183813, -115157, -3300), 7267, "漂浮石"));
		BOSSES.put("fafurion", new BossEntry(1, "水龍法利昂", 19740, 0, new Location(180491, 212424, -14848), 80322, "湧泉石"));
		BOSSES.put("lindvior", new BossEntry(1, "風龍林德拜爾", 29240, 0, new Location(46929, -28807, -1400), 0, "免道具"));
		BOSSES.put("helios", new BossEntry(1, "赫利奧斯", 29305, 0, new Location(183295, 42731, -4560), 0, "免道具"));
		BOSSES.put("etina", new BossEntry(1, "耶提斯·潘·艾帝納", 29318, 0, new Location(-245751, 187867, 2944), 0, "免道具"));
		BOSSES.put("beleth", new BossEntry(1, "巴列斯 (Beleth)", 29118, 0, new Location(16323, 213138, -9357), 0, "免道具"));
		BOSSES.put("kelbim", new BossEntry(1, "卡爾比姆", 29266, 0, new Location(-55748, 59876, -264), 0, "免道具"));
		BOSSES.put("trasken", new BossEntry(1, "特拉斯肯", 29197, 0, new Location(87696, -172544, -1584), 0, "免道具"));

		// ==================== 分頁 2：經典中階野外首領 (5隻) ====================
		BOSSES.put("lilith", new BossEntry(2, "莉莉絲 (四大陵墓)", 25283, 0, new Location(178280, -84440, -7216), 0, "免道具"));
		BOSSES.put("anakim", new BossEntry(2, "亞納 (傲慢之塔天台)", 25286, 0, new Location(114660, 16560, 5128), 0, "免道具"));
		BOSSES.put("orfen", new BossEntry(2, "奧爾芬", 29325, 0, new Location(55024, 17368, -5412), 0, "免道具"));
		BOSSES.put("queenant", new BossEntry(2, "巨蟻女王", 29381, 0, new Location(-21610, 181594, -5734), 0, "免道具"));
		BOSSES.put("core", new BossEntry(2, "核心 (Core)", 29006, 0, new Location(17726, 108915, -6480), 0, "免道具"));

		// ==================== 分頁 3：高階即時副本首領 (一鍵直進副本王房) ====================
		BOSSES.put("balok", new BossEntry(3, "巴洛克 (水晶神諭)", 29218, 167, null, 0, "免道具"));
		BOSSES.put("baylor", new BossEntry(3, "貝勒 (水晶監獄)", 29099, 320, null, 0, "免道具"));
		BOSSES.put("istina_c", new BossEntry(3, "伊斯蒂娜 (普通)", 29195, 169, null, 0, "免道具"));
		BOSSES.put("istina_e", new BossEntry(3, "伊斯蒂娜 (極限)", 29195, 170, null, 0, "免道具"));
		BOSSES.put("octavis_c", new BossEntry(3, "奧克塔維斯 (普通)", 29194, 180, null, 0, "免道具"));
		BOSSES.put("octavis_e", new BossEntry(3, "奧克塔維斯 (極限)", 29194, 181, null, 0, "免道具"));
		BOSSES.put("tauti_c", new BossEntry(3, "塔武提 (普通)", 29236, 218, null, 0, "免道具"));
		BOSSES.put("tauti_e", new BossEntry(3, "塔武提 (極限)", 29236, 219, null, 34899, "黑暗鑰匙(極限)"));
		BOSSES.put("freya_c", new BossEntry(3, "芙蕾雅 (普通)", 29179, 139, null, 0, "免道具"));
		BOSSES.put("freya_e", new BossEntry(3, "芙蕾雅 (極限)", 29179, 288, null, 0, "免道具"));
		BOSSES.put("frintezza", new BossEntry(3, "弗林特薩 (諸侯參拜室)", 29046, 0, new Location(112840, -76120, 48), 8073, "結界解除卷軸"));
		BOSSES.put("zaken", new BossEntry(3, "札肯 (上級船艙)", 29181, 135, null, 0, "免道具"));
		BOSSES.put("camille", new BossEntry(3, "卡米爾 (彌賽亞堡壘)", 26236, 266, null, 0, "免道具"));
	}

	public GrandBossHub()
	{
		addStartNpc(NPC_ID);
		addFirstTalkId(NPC_ID);
		addTalkId(NPC_ID);
	}

	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		sendMainMenu(npc, player);
		return null;
	}

	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equals("menu_main"))
		{
			sendMainMenu(npc, player);
		}
		else if (event.startsWith("cat_"))
		{
			final int cat = Integer.parseInt(event.substring(4));
			sendCategoryMenu(npc, player, cat);
		}
		else if (event.equals("menu_shop"))
		{
			sendShopMenu(npc, player);
		}
		else if (event.startsWith("tp_"))
		{
			final String bossKey = event.substring(3);
			final BossEntry entry = BOSSES.get(bossKey);
			if (entry != null)
			{
				if (entry.instanceId > 0)
				{
					final Instance world = InstanceManager.getInstance().createInstance(entry.instanceId, player);
					if (world != null)
					{
						if (player.isInParty() && player.getParty().isLeader(player))
						{
							for (Player member : player.getParty().getMembers())
							{
								if (member.isInsideRadius3D(npc, 1000))
								{
									member.teleToLocation(world.getEnterLocation(), world);
								}
							}
						}
						else
						{
							player.teleToLocation(world.getEnterLocation(), world);
						}
					}
				}
				else if (entry.entranceLoc != null)
				{
					player.teleToLocation(entry.entranceLoc, true);
					if (bossKey.equals("frintezza"))
					{
						startQuestTimer("SPAWN_FRINTEZZA", 2000, null, player);
					}
					else if (bossKey.equals("lilith"))
					{
						startQuestTimer("SPAWN_LILITH", 2000, null, player);
					}
					else if (bossKey.equals("anakim"))
					{
						startQuestTimer("SPAWN_ANAKIM", 2000, null, player);
					}
				}
			}
		}
		else if (event.startsWith("buy_"))
		{
			final BossEntry entry = BOSSES.get(event.substring(4));
			if ((entry != null) && (entry.itemId > 0))
			{
				if ((getQuestItemsCount(player, FESTIVAL_ADENA) < COST_FA) || (getQuestItemsCount(player, ADENA) < COST_ADENA))
				{
					player.sendMessage("材料不足！需要：慶典金幣 x50 + 天幣 2,000,000。");
				}
				else
				{
					takeItems(player, FESTIVAL_ADENA, COST_FA);
					takeItems(player, ADENA, COST_ADENA);
					giveItems(player, entry.itemId, 1);
					player.sendMessage("成功兌換【" + entry.itemName + "】x1！");
				}
			}
			sendShopMenu(npc, player);
		}
		else if (event.equals("SPAWN_FRINTEZZA"))
		{
			// 在諸侯參拜室中央生成 猩紅的凡赫爾特 (29046)
			addSpawn(29046, 112840, -75500, 48, 49152, false, 1800000);
			if (player != null)
			{
				player.sendMessage("【系統】猩紅的凡赫爾特已降臨諸侯參拜室！");
			}
		}
		else if (event.equals("SPAWN_LILITH"))
		{
			// 在四大陵墓(帝國大殿)中央生成 經典戰鬥版莉莉絲 (25283)，避免無限重生
			addSpawn(25283, 178280, -83800, -7216, 49152, false, 1800000);
			if (player != null)
			{
				player.sendMessage("【系統】莉莉絲已降臨四大陵墓（帝國大殿）！");
			}
		}
		else if (event.equals("SPAWN_ANAKIM"))
		{
			// 在傲慢之塔天台生成 經典戰鬥版亞納 (25286)，避免無限重生
			addSpawn(25286, 114300, 16100, 5128, 32768, false, 1800000);
			if (player != null)
			{
				player.sendMessage("【系統】大天使亞納已降臨傲慢之塔天台！");
			}
		}
		return null;
	}

	private void sendMainMenu(Npc npc, Player player)
	{
		final String prefix = "bypass -h npc_" + npc.getObjectId() + "_Script GrandBossHub ";
		final StringBuilder sb = new StringBuilder();
		sb.append("<html><body><title>全首領傳送總管</title>");
		sb.append("<center><font color=\"LEVEL\">★ 全服 28 大首領入口傳送專員 ★</font><br>");
		sb.append("單人或一般組隊皆可直接挑戰（無聯軍限制）<br><br>");
		sb.append("<Button ALIGN=LEFT ICON=\"TELEPORT\" action=\"").append(prefix).append("cat_1\">【分頁一】野外史詩巨龍與帝王 (10隻)</Button>");
		sb.append("<Button ALIGN=LEFT ICON=\"TELEPORT\" action=\"").append(prefix).append("cat_2\">【分頁二】經典中階野外首領 (5隻)</Button>");
		sb.append("<Button ALIGN=LEFT ICON=\"TELEPORT\" action=\"").append(prefix).append("cat_3\">【分頁三】高階即時副本首領 (一鍵直入)</Button><br>");
		sb.append("<Button ALIGN=LEFT ICON=\"QUEST\" action=\"").append(prefix).append("menu_shop\">【兌換處】首領專屬入場道具兌換</Button>");
		sb.append("</center></body></html>");
		sendHtml(npc, player, sb.toString());
	}

	private void sendCategoryMenu(Npc npc, Player player, int category)
	{
		final String prefix = "bypass -h npc_" + npc.getObjectId() + "_Script GrandBossHub ";
		final String title = (category == 1) ? "野外史詩巨龍與帝王" : ((category == 2) ? "經典中階野外首領" : "高階即時副本首領 (一鍵直入)");
		final StringBuilder sb = new StringBuilder();
		sb.append("<html><body><title>").append(title).append("</title>");
		sb.append("<center><font color=\"LEVEL\">★ ").append(title).append(" ★</font><br>");
		sb.append("<table width=290>");
		for (Map.Entry<String, BossEntry> e : BOSSES.entrySet())
		{
			final BossEntry b = e.getValue();
			if (b.category != category)
			{
				continue;
			}
			final String stTag;
			if (b.instanceId > 0)
			{
				stTag = "<font color=\"00CCFF\">[直進副本]</font>";
			}
			else
			{
				final int status = GrandBossManager.getInstance().getStatus(b.bossId);
				stTag = (status == 0) ? "<font color=\"00FF00\">[可挑戰]</font>" : "<font color=\"FF3333\">[冷卻/戰鬥]</font>";
			}
			sb.append("<tr><td><a action=\"").append(prefix).append("tp_").append(e.getKey()).append("\">")
			  .append(b.name).append("</a></td><td align=right>").append(stTag).append("</td></tr>");
		}
		sb.append("</table><br><Button ALIGN=LEFT ICON=\"RETURN\" action=\"").append(prefix).append("menu_main\">返回主分類選單</Button>");
		sb.append("</center></body></html>");
		sendHtml(npc, player, sb.toString());
	}

	private void sendShopMenu(Npc npc, Player player)
	{
		final String prefix = "bypass -h npc_" + npc.getObjectId() + "_Script GrandBossHub ";
		final StringBuilder sb = new StringBuilder();
		sb.append("<html><body><title>入場道具兌換處</title>");
		sb.append("<center><font color=\"LEVEL\">★ 官方指定入場道具兌換 ★</font><br>");
		sb.append("每次兌換消耗：<font color=\"FFCC00\">慶典金幣 x50 + 天幣 200萬</font><br>");
		sb.append("（未列出之首領皆比照官方免道具直接進場）<br><br>");
		for (Map.Entry<String, BossEntry> e : BOSSES.entrySet())
		{
			final BossEntry b = e.getValue();
			if (b.itemId > 0)
			{
				sb.append("<Button ALIGN=LEFT ICON=\"NORMAL\" action=\"").append(prefix).append("buy_")
				  .append(e.getKey()).append("\">兌換：").append(b.itemName).append(" (").append(b.name).append(")</Button>");
			}
		}
		sb.append("<br><Button ALIGN=LEFT ICON=\"RETURN\" action=\"").append(prefix).append("menu_main\">返回主分類選單</Button>");
		sb.append("</center></body></html>");
		sendHtml(npc, player, sb.toString());
	}

	private void sendHtml(Npc npc, Player player, String html)
	{
		final NpcHtmlMessage msg = new NpcHtmlMessage(npc.getObjectId());
		msg.setHtml(html);
		player.sendPacket(msg);
	}

	public static void main(String[] args)
	{
		new GrandBossHub();
	}
}

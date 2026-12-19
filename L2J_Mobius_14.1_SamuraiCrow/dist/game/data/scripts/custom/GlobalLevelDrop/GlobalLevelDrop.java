package custom.GlobalLevelDrop;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.logging.Logger;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.npc.OnAttackableKill;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * 全等級怪物自訂掉落腳本 (強化高等打低等防洗機制)
 */
public class GlobalLevelDrop extends Script
{
	private static final Logger LOGGER = Logger.getLogger(GlobalLevelDrop.class.getName());
	private static final String CONFIG_PATH = "./config/Custom/GlobalLevelDrop.ini";
	
	private static boolean _enabled = true;
	private static boolean _onlyNormalMonsters = true;
	private static int _maxLevelDiff = 9;
	
	// 一般貨幣/道具清單
	private static final List<DropItemHolder> _dropsLv1_40 = new ArrayList<>();
	private static final List<DropItemHolder> _dropsLv41_70 = new ArrayList<>();
	private static final List<DropItemHolder> _dropsLv71_100 = new ArrayList<>();
	private static final List<DropItemHolder> _dropsLv101_130 = new ArrayList<>();
	
	// 隨機裝備池與機率
	private static double _equipChanceLv1_40 = 0;
	private static final List<Integer> _equipPoolLv1_40 = new ArrayList<>();
	
	private static double _equipChanceLv41_70 = 0;
	private static final List<Integer> _equipPoolLv41_70 = new ArrayList<>();
	
	private static double _equipChanceLv71_100 = 0;
	private static final List<Integer> _equipPoolLv71_100 = new ArrayList<>();
	
	private static double _equipChanceLv101_130 = 0;
	private static final List<Integer> _equipPoolLv101_130 = new ArrayList<>();
	
	private static class DropItemHolder
	{
		final int itemId;
		final long minCount;
		final long maxCount;
		final double chance;
		
		DropItemHolder(int itemId, long minCount, long maxCount, double chance)
		{
			this.itemId = itemId;
			this.minCount = minCount;
			this.maxCount = maxCount;
			this.chance = chance;
		}
	}
	
	public GlobalLevelDrop()
	{
		loadConfig();
	}
	
	@Override
	public void reload()
	{
		loadConfig();
		super.reload();
	}
	
	public static void loadConfig()
	{
		_dropsLv1_40.clear();
		_dropsLv41_70.clear();
		_dropsLv71_100.clear();
		_dropsLv101_130.clear();
		
		_equipPoolLv1_40.clear();
		_equipPoolLv41_70.clear();
		_equipPoolLv71_100.clear();
		_equipPoolLv101_130.clear();
		
		final Properties props = new Properties();
		final File file = new File(CONFIG_PATH);
		if (!file.exists())
		{
			LOGGER.warning("[GlobalLevelDrop] 找不到設定檔: " + CONFIG_PATH);
			return;
		}
		
		try (InputStream is = new FileInputStream(file))
		{
			props.load(is);
			_enabled = Boolean.parseBoolean(props.getProperty("EnableGlobalLevelDrop", "True").trim());
			_onlyNormalMonsters = Boolean.parseBoolean(props.getProperty("OnlyNormalMonsters", "True").trim());
			_maxLevelDiff = Integer.parseInt(props.getProperty("MaxLevelDifference", "9").trim());
			
			// 讀取一般貨幣與道具
			parseDropList(props.getProperty("Drop_Lv1_40", ""), _dropsLv1_40);
			parseDropList(props.getProperty("Drop_Lv41_70", ""), _dropsLv41_70);
			parseDropList(props.getProperty("Drop_Lv71_100", ""), _dropsLv71_100);
			parseDropList(props.getProperty("Drop_Lv101_130", ""), _dropsLv101_130);
			
			// 讀取隨機裝備池
			_equipChanceLv1_40 = Double.parseDouble(props.getProperty("EquipChance_Lv1_40", "0").trim());
			parseEquipPool(props.getProperty("EquipPool_Lv1_40", ""), _equipPoolLv1_40);
			
			_equipChanceLv41_70 = Double.parseDouble(props.getProperty("EquipChance_Lv41_70", "0").trim());
			parseEquipPool(props.getProperty("EquipPool_Lv41_70", ""), _equipPoolLv41_70);
			
			_equipChanceLv71_100 = Double.parseDouble(props.getProperty("EquipChance_Lv71_100", "0").trim());
			parseEquipPool(props.getProperty("EquipPool_Lv71_100", ""), _equipPoolLv71_100);
			
			_equipChanceLv101_130 = Double.parseDouble(props.getProperty("EquipChance_Lv101_130", "0").trim());
			parseEquipPool(props.getProperty("EquipPool_Lv101_130", ""), _equipPoolLv101_130);
			
			LOGGER.info("[GlobalLevelDrop] 設定檔載入成功！狀態: " + (_enabled ? "開啟" : "關閉") + " | 最大等級差限制: " + _maxLevelDiff);
		}
		catch (Exception e)
		{
			LOGGER.warning("[GlobalLevelDrop] 讀取設定檔失敗: " + e.getMessage());
		}
	}
	
	private static void parseDropList(String data, List<DropItemHolder> targetList)
	{
		if ((data == null) || data.trim().isEmpty())
		{
			return;
		}
		
		for (String entry : data.split(";"))
		{
			final String[] parts = entry.trim().split(",");
			if (parts.length == 4)
			{
				try
				{
					final int itemId = Integer.parseInt(parts[0].trim());
					final long min = Long.parseLong(parts[1].trim());
					final long max = Long.parseLong(parts[2].trim());
					final double chance = Double.parseDouble(parts[3].trim());
					targetList.add(new DropItemHolder(itemId, min, max, chance));
				}
				catch (NumberFormatException e)
				{
					LOGGER.warning("[GlobalLevelDrop] 道具格式解析錯誤: " + entry);
				}
			}
		}
	}
	
	private static void parseEquipPool(String data, List<Integer> targetPool)
	{
		if ((data == null) || data.trim().isEmpty())
		{
			return;
		}
		
		for (String idStr : data.split(","))
		{
			final String trimmed = idStr.trim();
			if (!trimmed.isEmpty())
			{
				try
				{
					targetPool.add(Integer.parseInt(trimmed));
				}
				catch (NumberFormatException e)
				{
					LOGGER.warning("[GlobalLevelDrop] 裝備ID解析錯誤: " + trimmed);
				}
			}
		}
	}
	
	@RegisterEvent(EventType.ON_ATTACKABLE_KILL)
	@RegisterType(ListenerRegisterType.NPC)
	public void onAttackableKill(OnAttackableKill event)
	{
		if (!_enabled)
		{
			return;
		}
		
		final Player player = event.getAttacker();
		final Attackable monster = event.getTarget();
		if ((player == null) || (monster == null))
		{
			return;
		}
		
		// 排除假人 (Fake Player) 避免洗道具
		if (player.isFakePlayer())
		{
			return;
		}
		
		if (_onlyNormalMonsters && (!monster.isMonster() || monster.isRaid() || monster.isRaidMinion()))
		{
			return;
		}
		
		// 嚴格等級差過濾 (例如 100 級打 40 級怪，差距 60 > 9，直接擋掉不掉落)
		final int playerLevel = player.getLevel();
		final int mobLevel = monster.getLevel();
		if ((_maxLevelDiff > 0) && (Math.abs(playerLevel - mobLevel) > _maxLevelDiff))
		{
			return;
		}
		
		final List<DropItemHolder> dropTable;
		final double equipChance;
		final List<Integer> equipPool;
		
		if ((mobLevel >= 1) && (mobLevel <= 40))
		{
			dropTable = _dropsLv1_40;
			equipChance = _equipChanceLv1_40;
			equipPool = _equipPoolLv1_40;
		}
		else if ((mobLevel >= 41) && (mobLevel <= 70))
		{
			dropTable = _dropsLv41_70;
			equipChance = _equipChanceLv41_70;
			equipPool = _equipPoolLv41_70;
		}
		else if ((mobLevel >= 71) && (mobLevel <= 100))
		{
			dropTable = _dropsLv71_100;
			equipChance = _equipChanceLv71_100;
			equipPool = _equipPoolLv71_100;
		}
		else if ((mobLevel >= 101) && (mobLevel <= 130))
		{
			dropTable = _dropsLv101_130;
			equipChance = _equipChanceLv101_130;
			equipPool = _equipPoolLv101_130;
		}
		else
		{
			return;
		}
		
		// 1. 執行貨幣與一般道具掉落
		for (DropItemHolder drop : dropTable)
		{
			if (Rnd.get(100.0) < drop.chance)
			{
				final long count = (drop.minCount >= drop.maxCount) ? drop.minCount : Rnd.get(drop.minCount, drop.maxCount);
				if (count > 0)
				{
					monster.dropItem(player, drop.itemId, count);
				}
			}
		}
		
		// 2. 執行隨機裝備池抽取
		if (!equipPool.isEmpty() && (equipChance > 0) && (Rnd.get(100.0) < equipChance))
		{
			final int randomEquipId = equipPool.get(Rnd.get(equipPool.size()));
			monster.dropItem(player, randomEquipId, 1);
		}
	}
	
	public static void main(String[] args)
	{
		new GlobalLevelDrop();
	}
}

/*
 * Copyright (c) 2013 L2jMobius
 * 
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be
 * included in all copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR
 * IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package org.l2jmobius.loginserver.network.serverpackets;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

import org.l2jmobius.commons.network.buffer.WriteBuffer;
import org.l2jmobius.loginserver.data.GameServerTable;
import org.l2jmobius.loginserver.data.GameServerTable.GameServerInfo;
import org.l2jmobius.loginserver.network.LoginClient;
import org.l2jmobius.loginserver.network.gameserverpackets.receive.ServerStatus;

/**
 * This class represents a packet containing the list of available game servers.<br>
 * It provides details such as IP addresses, ports, player counts, and server status to the client.
 */
public class ServerList extends LoginServerPacket
{
	protected static final Logger LOGGER = Logger.getLogger(ServerList.class.getName());
	
	private final List<ServerData> _servers;
	private final int _lastServer;
	
	class ServerData
	{
		protected byte[] _ip;
		protected int _port;
		protected int _ageLimit;
		protected boolean _pvp;
		protected int _currentPlayers;
		protected int _maxPlayers;
		protected boolean _brackets;
		protected boolean _clock;
		protected int _status;
		protected int _serverId;
		protected boolean _testServer;
		
		ServerData(LoginClient client, GameServerInfo gsi)
		{
			try
			{
				_ip = InetAddress.getByName(gsi.getServerAddress(InetAddress.getByName(client.getIp()))).getAddress();
			}
			catch (UnknownHostException e)
			{
				LOGGER.warning(getClass().getSimpleName() + ": " + e.getMessage());
				_ip = new byte[4];
				_ip[0] = 127;
				_ip[1] = 0;
				_ip[2] = 0;
				_ip[3] = 1;
			}
			
			_port = gsi.getPort();
			_pvp = gsi.isPvp();
			_testServer = gsi.isTestServer();
			_clock = gsi.isShowingClock();
			_currentPlayers = gsi.getCurrentPlayerCount();
			_maxPlayers = gsi.getMaxPlayers();
			_ageLimit = 0;
			_brackets = gsi.isShowingBrackets();
			
			// If server GM-only - show status only to GMs.
			_status = (client.getAccessLevel() < 0) || ((gsi.getStatus() == ServerStatus.STATUS_GM_ONLY) && (client.getAccessLevel() <= 0)) ? ServerStatus.STATUS_DOWN : gsi.getStatus();
			_serverId = gsi.getId();
		}
	}
	
	/**
	 * Initializes a new {@code ServerList} object for a specific client.<br>
	 * This constructor populates the server list based on registered game servers.<br>
	 * It filters out GM-only servers if the user lacks sufficient permissions.
	 * @param client The {@code LoginClient} instance associated with this request.
	 */
	public ServerList(LoginClient client)
	{
		_servers = new ArrayList<>(GameServerTable.getInstance().getRegisteredGameServers().size());
		_lastServer = client.getLastServer();
		for (GameServerInfo gsi : GameServerTable.getInstance().getRegisteredGameServers().values())
		{
			// Hide GM-only servers from non-GM accounts.
			if ((gsi.getStatus() == ServerStatus.STATUS_GM_ONLY) && (client.getAccessLevel() < 1))
			{
				continue;
			}
			
			_servers.add(new ServerData(client, gsi));
		}
	}
	
	@Override
	protected void writeImpl(LoginClient client, WriteBuffer buffer)
	{
		buffer.writeByte(0x04);
		buffer.writeByte(_servers.size());
		buffer.writeByte(_lastServer);
		for (ServerData server : _servers)
		{
			buffer.writeByte(server._serverId); // Server id.
			
			buffer.writeByte(server._ip[0] & 0xff);
			buffer.writeByte(server._ip[1] & 0xff);
			buffer.writeByte(server._ip[2] & 0xff);
			buffer.writeByte(server._ip[3] & 0xff);
			
			buffer.writeInt(server._port);
			buffer.writeByte(server._ageLimit); // Age Limit 0, 15, 18.
			buffer.writeByte(server._pvp ? 1 : 0);
			buffer.writeShort(server._currentPlayers);
			buffer.writeShort(server._maxPlayers);
			buffer.writeByte(server._status == ServerStatus.STATUS_DOWN ? 0 : 1);
			
			int bits = 0;
			if (server._testServer)
			{
				bits |= 0x04;
			}
			
			if (server._clock)
			{
				bits |= 0x02;
			}
			
			buffer.writeInt(bits);
			buffer.writeByte(server._brackets ? 1 : 0);
		}
	}
}

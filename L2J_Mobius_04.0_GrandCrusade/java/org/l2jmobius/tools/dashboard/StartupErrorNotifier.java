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
package org.l2jmobius.tools.dashboard;

import java.awt.AWTException;
import java.awt.Frame;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.TrayIcon.MessageType;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import javax.swing.Timer;

import org.l2jmobius.tools.dashboard.logging.ConsoleMessage;
import org.l2jmobius.tools.dashboard.logging.ControlCenterLog;
import org.l2jmobius.tools.dashboard.logging.MessageSeverity;
import org.l2jmobius.tools.dashboard.runtime.ServiceObserver;
import org.l2jmobius.tools.dashboard.runtime.ServicePhase;
import org.l2jmobius.tools.dashboard.settings.ControlCenterSettings;

/**
 * Shows a desktop notification when a managed service logged errors or warnings while starting.
 * @author Notorion
 */
public final class StartupErrorNotifier implements ServiceObserver
{
	private static final int LAST_LINES_DELAY = 1000; // The console can still deliver lines after the phase changed.
	private static final int NOTIFICATION_TIME = 15000;
	
	private final ControlCenterSettings _settings;
	private final Frame _window;
	private final String _serviceName;
	private final Runnable _openLogs;
	private final AtomicInteger _errorCount = new AtomicInteger();
	private final AtomicInteger _warningCount = new AtomicInteger();
	private final AtomicBoolean _starting = new AtomicBoolean();
	private volatile boolean _counting;
	
	public StartupErrorNotifier(ControlCenterSettings settings, Frame window, String serviceName, Runnable openLogs)
	{
		_settings = settings;
		_window = window;
		_serviceName = serviceName;
		_openLogs = openLogs;
	}
	
	@Override
	public void phaseChanged(ServicePhase phase, String detail)
	{
		switch (phase)
		{
			case LAUNCHING: // Can be reported again after a crash, so it keeps the lines counted so far.
			{
				_starting.set(true);
				_counting = true;
				break;
			}
			case ONLINE:
			case FAILED:
			case OFFLINE: // The process ended before its port opened.
			{
				if (_starting.getAndSet(false))
				{
					final Timer timer = new Timer(LAST_LINES_DELAY, event -> showNotification());
					timer.setRepeats(false);
					timer.start();
				}
				break;
			}
			default:
			{
				_starting.set(false);
				_counting = false;
				_errorCount.set(0);
				_warningCount.set(0);
				break;
			}
		}
	}
	
	@Override
	public void consoleMessage(ConsoleMessage message)
	{
		if (!_counting)
		{
			return;
		}
		
		if (message.severity() == MessageSeverity.WARNING)
		{
			_warningCount.incrementAndGet();
		}
		else if ((message.severity() == MessageSeverity.ERROR) && !message.text().stripLeading().startsWith("at ")) // Stack trace lines belong to the error above them.
		{
			_errorCount.incrementAndGet();
		}
	}
	
	private void showNotification()
	{
		if (_starting.get())
		{
			return; // Launching again, the next phase shows all lines at once.
		}
		
		_counting = false;
		final int errors = _errorCount.getAndSet(0);
		final int warnings = _warningCount.getAndSet(0);
		if (((errors == 0) && (warnings == 0)) || !_settings.isStartupErrorNotificationsEnabled() || !SystemTray.isSupported())
		{
			return;
		}
		
		final SystemTray tray = SystemTray.getSystemTray();
		final TrayIcon trayIcon = new TrayIcon(_window.getIconImages().get(0), _serviceName);
		trayIcon.setImageAutoSize(true);
		final Timer cleanupTimer = new Timer(NOTIFICATION_TIME, event -> tray.remove(trayIcon));
		cleanupTimer.setRepeats(false);
		trayIcon.addActionListener(event ->
		{
			cleanupTimer.stop();
			tray.remove(trayIcon);
			_window.setVisible(true);
			_window.setExtendedState(_window.getExtendedState() & ~Frame.ICONIFIED);
			_window.toFront();
			_openLogs.run();
		});
		
		try
		{
			tray.add(trayIcon);
			trayIcon.displayMessage(_serviceName + " startup problems", "Error lines: " + errors + ", warning lines: " + warnings + ". Click to open the logs.", errors > 0 ? MessageType.ERROR : MessageType.WARNING);
			cleanupTimer.start();
		}
		catch (AWTException e)
		{
			ControlCenterLog.write(_serviceName + " startup notification failed: " + e.getMessage());
		}
	}
}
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
package org.l2jmobius.gameserver.mechanics.captcha;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.util.DDSConverter;

/**
 * This class handles the generation and validation of visual CAPTCHA images.<br>
 * It is used to verify that a {@code Player} is human rather than an automated bot.
 */
public class Captcha
{
	private static final char[] CAPTCHA_TEXT_POSSIBILITIES =
	{
		'A',
		'B',
		'C',
		'D',
		'E',
		'F',
		'G',
		'H',
		'K',
		'L',
		'M',
		'P',
		'R',
		'S',
		'T',
		'U',
		'W',
		'X',
		'Y',
		'Z'
	};
	private static final int CAPTCHA_WORD_LENGTH = 5;
	
	private static final int CAPTCHA_MIN_ID = 19000;
	private static final int CAPTCHA_MAX_ID = 25000;
	
	char[] captchaText;
	int captchaId;
	
	/**
	 * Initializes a new instance of the {@code Captcha} class.<br>
	 * This constructor sets up the default state for captcha generation.
	 */
	protected Captcha()
	{
	}
	
	/**
	 * Generates a list of unique captcha images.<br>
	 * This method populates a map with 1000 distinct entries.<br>
	 * It ensures that no two captchas share the same ID or text.
	 * @return A {@code Map} containing the generated {@code ImageData}.
	 */
	public synchronized Map<Integer, ImageData> createImageList()
	{
		final Map<Integer, ImageData> imageMap = new ConcurrentHashMap<>();
		for (int i = 0; i < 1000; i++)
		{
			do
			{
				captchaId = generateRandomCaptchaId();
				captchaText = generateCaptchaText();
			}
			while ((!imageMap.isEmpty() && imageMap.values().stream().anyMatch(txt -> txt.captchaText.equals(String.valueOf(captchaText)))) || imageMap.values().stream().anyMatch(s -> s.captchaID == captchaId));
			
			final ImageData dt = new ImageData();
			dt.captchaID = captchaId;
			dt.captchaText = String.valueOf(captchaText);
			// Convert once here, so nothing has to be converted while handing captchas out.
			dt.ddsData = DDSConverter.convertToDDS(generateCaptcha(captchaText)).array();
			imageMap.put(i, dt);
		}
		
		return imageMap;
	}
	
	/**
	 * Generates a random sequence of characters for the captcha.<br>
	 * It selects characters from a predefined set of possibilities.<br>
	 * The length of the result is determined by {@code CAPTCHA_WORD_LENGTH}.
	 * @return A {@code char[]} containing the generated captcha text.
	 */
	private static char[] generateCaptchaText()
	{
		final char[] text = new char[CAPTCHA_WORD_LENGTH];
		for (int i = 0; i < CAPTCHA_WORD_LENGTH; i++)
		{
			text[i] = CAPTCHA_TEXT_POSSIBILITIES[Rnd.get(CAPTCHA_TEXT_POSSIBILITIES.length)];
		}
		
		return text;
	}
	
	/**
	 * Generates a random unique identifier for a captcha.<br>
	 * The value is chosen from the range between {@code 19000} and {@code 25000}.
	 * @return The generated {@code int} id.
	 */
	private static int generateRandomCaptchaId()
	{
		return Rnd.get(CAPTCHA_MIN_ID, CAPTCHA_MAX_ID);
	}
	
	/**
	 * Creates a new {@code BufferedImage} containing a captcha image.<br>
	 * The method draws the provided text with random rotations and noise circles.
	 * @param text The array of characters to display in the captcha.
	 * @return A {@code BufferedImage} object representing the generated captcha.
	 */
	public static BufferedImage generateCaptcha(char[] text)
	{
		final Color textColor = new Color(38, 213, 30);
		final Color circleColor = new Color(73, 100, 151);
		final Font textFont = new Font("comic sans ms", Font.BOLD, 24);
		final int charsToPrint = 5;
		final int width = 256;
		final int height = 64;
		final int circlesToDraw = 8;
		final float horizMargin = 20.0f;
		final double rotationRange = 0.7; // this is radians
		final BufferedImage bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		
		final Graphics2D g = (Graphics2D) bufferedImage.getGraphics();
		
		// Draw an oval
		g.setColor(new Color(30, 31, 31));
		g.fillRect(0, 0, width, height);
		
		g.setColor(circleColor);
		for (int i = 0; i < circlesToDraw; i++)
		{
			final int circleRadius = (int) ((Math.random() * height) / 2.0);
			final int circleX = (int) ((Math.random() * width) - circleRadius);
			final int circleY = (int) ((Math.random() * height) - circleRadius);
			g.drawOval(circleX, circleY, circleRadius * 2, circleRadius * 2);
		}
		
		g.setColor(textColor);
		g.setFont(textFont);
		
		final FontMetrics fontMetrics = g.getFontMetrics();
		final int maxAdvance = fontMetrics.getMaxAdvance();
		final int fontHeight = fontMetrics.getHeight();
		
		final float spaceForLetters = (-horizMargin * 2.0F) + width;
		final float spacePerChar = spaceForLetters / (charsToPrint - 1.0f);
		
		for (int i = 0; i < charsToPrint; i++)
		{
			final char characterToShow = text[i];
			
			// This is a separate canvas used for the character so that we can rotate it independently.
			final int charWidth = fontMetrics.charWidth(characterToShow);
			final int charDim = Math.max(maxAdvance, fontHeight);
			final int halfCharDim = charDim / 2;
			
			final BufferedImage charImage = new BufferedImage(charDim, charDim, BufferedImage.TYPE_INT_ARGB);
			final Graphics2D charGraphics = charImage.createGraphics();
			charGraphics.translate(halfCharDim, halfCharDim);
			final double angle = (Math.random() - 0.5) * rotationRange;
			charGraphics.transform(AffineTransform.getRotateInstance(angle));
			charGraphics.translate(-halfCharDim, -halfCharDim);
			charGraphics.setColor(textColor);
			charGraphics.setFont(textFont);
			
			final int charX = (int) ((0.5 * charDim) - (0.5 * charWidth));
			final int ascent = fontMetrics.getAscent();
			charGraphics.drawString(String.valueOf(characterToShow), charX, ((charDim - ascent) / 2) + ascent);
			
			final float x = (horizMargin + (spacePerChar * i)) - (charDim / 2.0f);
			final int y = (height - charDim) / 2;
			g.drawImage(charImage, (int) x, y, charDim, charDim, null, null);
			
			charGraphics.dispose();
		}
		
		g.dispose();
		
		return bufferedImage;
	}
	
	/**
	 * Provides the global instance of the {@code Captcha} class.<br>
	 * This method follows the singleton pattern to ensure only one instance exists.
	 * @return The single instance of {@code Captcha}.
	 */
	public static Captcha getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static class SingletonHolder
	{
		protected static final Captcha INSTANCE = new Captcha();
	}
}

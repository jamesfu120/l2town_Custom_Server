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
package org.l2jmobius.gameserver.util;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.imageio.ImageIO;

/**
 * Provides utility methods to convert image files into the {@code DDS} format.<br>
 * This class helps in processing textures for use within the game engine.
 */
public class DDSConverter
{
	private static final Logger LOGGER = Logger.getLogger(DDSConverter.class.getName());
	
	protected static class Color
	{
		@Override
		public boolean equals(Object obj)
		{
			if (this == obj)
			{
				return true;
			}
			
			if ((obj == null) || (getClass() != obj.getClass()))
			{
				return false;
			}
			
			final Color color = (Color) obj;
			if (b != color.b)
			{
				return false;
			}
			
			if (g != color.g)
			{
				return false;
			}
			
			return r == color.r;
		}
		
		@Override
		public int hashCode()
		{
			int i = r;
			i = (29 * i) + g;
			i = (29 * i) + b;
			return i;
		}
		
		protected int r;
		protected int g;
		protected int b;
		
		public Color()
		{
			r = g = b = 0;
		}
		
		public Color(int i, int j, int k)
		{
			r = i;
			g = j;
			b = k;
		}
	}
	
	/**
	 * Converts a {@code BufferedImage} into a DDS formatted {@code ByteBuffer}.<br>
	 * This method automatically chooses the compression format based on transparency.<br>
	 * It uses DXT3 if alpha is present and DXT1 otherwise.
	 * @param bufferedimage The image to be converted.
	 * @return A {@code ByteBuffer} containing the DDS data, or {@code null} if the input is {@code null}.
	 */
	public static ByteBuffer convertToDDS(BufferedImage bufferedimage)
	{
		if (bufferedimage == null)
		{
			return null;
		}
		
		if (bufferedimage.getColorModel().hasAlpha())
		{
			return convertToDxt3(bufferedimage);
		}
		
		return convertToDxt1NoTransparency(bufferedimage);
	}
	
	/**
	 * Converts an image file into a {@code ByteBuffer} in DDS format.<br>
	 * This method automatically chooses the compression type based on alpha transparency.<br>
	 * It returns {@code null} if the file is missing, unreadable, or invalid.
	 * @param file The {@code File} object to be converted.
	 * @return A {@code ByteBuffer} containing the DDS data, or {@code null} if conversion fails.
	 */
	public static ByteBuffer convertToDDS(File file)
	{
		if (file == null)
		{
			String s = "nullValue.FileIsNull";
			LOGGER.severe(s + " " + new IllegalArgumentException(s));
			new IllegalArgumentException(s);
			return null;
		}
		
		if (!file.exists() || !file.canRead())
		{
			String s1 = "DDSConverter.NoFileOrNoPermission";
			LOGGER.severe(s1 + " " + new IllegalArgumentException(s1));
			new IllegalArgumentException(s1);
			return null;
		}
		
		BufferedImage bufferedimage = null;
		try
		{
			bufferedimage = ImageIO.read(file);
		}
		catch (IOException e)
		{
			LOGGER.log(Level.WARNING, "Error while reading Image that needs to be DDSConverted: ", e);
		}
		
		if (bufferedimage == null)
		{
			return null;
		}
		
		if (bufferedimage.getColorModel().hasAlpha())
		{
			return convertToDxt3(bufferedimage);
		}
		
		return convertToDxt1NoTransparency(bufferedimage);
	}
	
	/**
	 * Converts a {@code BufferedImage} to a DXT1 compressed format.<br>
	 * This method does not support transparency.<br>
	 * It returns the result as a {@code ByteBuffer}.
	 * @param bufferedimage The image to convert.
	 * @return A {@code ByteBuffer} containing the DXT1 data, or {@code null} if the input is {@code null}.
	 */
	public static ByteBuffer convertToDxt1NoTransparency(BufferedImage bufferedimage)
	{
		if (bufferedimage == null)
		{
			return null;
		}
		
		final int[] ai = new int[16];
		final int width = bufferedimage.getWidth();
		final int height = bufferedimage.getHeight();
		final int i = 128 + ((width * height) / 2);
		final ByteBuffer bytebuffer = ByteBuffer.allocate(i);
		bytebuffer.order(ByteOrder.LITTLE_ENDIAN);
		buildHeaderDxt1(bytebuffer, width, height);
		final int j = width / 4;
		final int k = height / 4;
		for (int l = 0; l < k; l++)
		{
			for (int i1 = 0; i1 < j; i1++)
			{
				final BufferedImage bufferedimage1 = bufferedimage.getSubimage(i1 * 4, l * 4, 4, 4);
				bufferedimage1.getRGB(0, 0, 4, 4, ai, 0, 4);
				final Color[] acolor = getColors888(ai);
				for (int j1 = 0; j1 < ai.length; j1++)
				{
					ai[j1] = getPixel565(acolor[j1]);
					acolor[j1] = getColor565(ai[j1]);
				}
				
				final int[] ai1 = determineExtremeColors(acolor);
				if (ai[ai1[0]] < ai[ai1[1]])
				{
					final int k1 = ai1[0];
					ai1[0] = ai1[1];
					ai1[1] = k1;
				}
				
				bytebuffer.putShort((short) ai[ai1[0]]);
				bytebuffer.putShort((short) ai[ai1[1]]);
				final long l1 = computeBitMask(acolor, ai1);
				bytebuffer.putInt((int) l1);
			}
		}
		
		return bytebuffer;
	}
	
	/**
	 * Converts a {@code BufferedImage} into a DXT3 compressed format.<br>
	 * This method handles images with alpha channels.<br>
	 * If the image has no alpha, it falls back to DXT1 compression.
	 * @param bufferedimage The source image to convert.
	 * @return A {@code ByteBuffer} containing the compressed data or {@code null} if the input is {@code null}.
	 */
	public static ByteBuffer convertToDxt3(BufferedImage bufferedimage)
	{
		if (bufferedimage == null)
		{
			return null;
		}
		
		if (!bufferedimage.getColorModel().hasAlpha())
		{
			return convertToDxt1NoTransparency(bufferedimage);
		}
		
		final int[] ai = new int[16];
		final int width = bufferedimage.getWidth();
		final int height = bufferedimage.getHeight();
		final int i = 128 + (width * height);
		final ByteBuffer bytebuffer = ByteBuffer.allocate(i);
		bytebuffer.order(ByteOrder.LITTLE_ENDIAN);
		buildHeaderDxt3(bytebuffer, width, height);
		final int j = width / 4;
		final int k = height / 4;
		for (int l = 0; l < k; l++)
		{
			for (int i1 = 0; i1 < j; i1++)
			{
				final BufferedImage bufferedimage1 = bufferedimage.getSubimage(i1 * 4, l * 4, 4, 4);
				bufferedimage1.getRGB(0, 0, 4, 4, ai, 0, 4);
				final Color[] acolor = getColors888(ai);
				for (int j1 = 0; j1 < ai.length; j1 += 2)
				{
					bytebuffer.put((byte) ((ai[j1] >>> 28) | (ai[j1 + 1] >>> 24)));
				}
				
				for (int k1 = 0; k1 < ai.length; k1++)
				{
					ai[k1] = getPixel565(acolor[k1]);
					acolor[k1] = getColor565(ai[k1]);
				}
				
				final int[] ai1 = determineExtremeColors(acolor);
				if (ai[ai1[0]] < ai[ai1[1]])
				{
					int l1 = ai1[0];
					ai1[0] = ai1[1];
					ai1[1] = l1;
				}
				
				bytebuffer.putShort((short) ai[ai1[0]]);
				bytebuffer.putShort((short) ai[ai1[1]]);
				final long l2 = computeBitMask(acolor, ai1);
				bytebuffer.putInt((int) l2);
			}
		}
		
		return bytebuffer;
	}
	
	/**
	 * Constructs the header for a DXT1 compressed texture.<br>
	 * This method populates the {@code ByteBuffer} with specific magic numbers and dimensions.
	 * @param bytebuffer The buffer where the header will be written.
	 * @param i The height of the image.
	 * @param j The width of the image.
	 */
	protected static void buildHeaderDxt1(ByteBuffer bytebuffer, int i, int j)
	{
		bytebuffer.rewind();
		bytebuffer.put((byte) 68);
		bytebuffer.put((byte) 68);
		bytebuffer.put((byte) 83);
		bytebuffer.put((byte) 32);
		bytebuffer.putInt(124);
		final int k = 0xa1007;
		bytebuffer.putInt(k);
		bytebuffer.putInt(j);
		bytebuffer.putInt(i);
		bytebuffer.putInt((i * j) / 2);
		bytebuffer.putInt(0);
		bytebuffer.putInt(0);
		bytebuffer.position(bytebuffer.position() + 44);
		bytebuffer.putInt(32);
		bytebuffer.putInt(4);
		bytebuffer.put((byte) 68);
		bytebuffer.put((byte) 88);
		bytebuffer.put((byte) 84);
		bytebuffer.put((byte) 49);
		bytebuffer.putInt(0);
		bytebuffer.putInt(0);
		bytebuffer.putInt(0);
		bytebuffer.putInt(0);
		bytebuffer.putInt(0);
		bytebuffer.putInt(4096);
		bytebuffer.putInt(0);
		bytebuffer.position(bytebuffer.position() + 12);
	}
	
	/**
	 * Constructs the header for a DXT3 compressed texture.<br>
	 * This method populates the {@code ByteBuffer} with specific magic numbers and dimensions.
	 * @param bytebuffer The buffer where the header data will be written.
	 * @param i The height of the image.
	 * @param j The width of the image.
	 */
	protected static void buildHeaderDxt3(ByteBuffer bytebuffer, int i, int j)
	{
		bytebuffer.rewind();
		bytebuffer.put((byte) 68);
		bytebuffer.put((byte) 68);
		bytebuffer.put((byte) 83);
		bytebuffer.put((byte) 32);
		bytebuffer.putInt(124);
		final int k = 0xa1007;
		bytebuffer.putInt(k);
		bytebuffer.putInt(j);
		bytebuffer.putInt(i);
		bytebuffer.putInt(i * j);
		bytebuffer.putInt(0);
		bytebuffer.putInt(0);
		bytebuffer.position(bytebuffer.position() + 44);
		bytebuffer.putInt(32);
		bytebuffer.putInt(4);
		bytebuffer.put((byte) 68);
		bytebuffer.put((byte) 88);
		bytebuffer.put((byte) 84);
		bytebuffer.put((byte) 51);
		bytebuffer.putInt(0);
		bytebuffer.putInt(0);
		bytebuffer.putInt(0);
		bytebuffer.putInt(0);
		bytebuffer.putInt(0);
		bytebuffer.putInt(4096);
		bytebuffer.putInt(0);
		bytebuffer.position(bytebuffer.position() + 12);
	}
	
	/**
	 * Finds the two colors with the greatest distance from each other in an array.<br>
	 * This method identifies the most extreme color pair for compression purposes.
	 * @param acolor An array of {@code Color} objects to analyze.
	 * @return An array containing the indices of the two most distant colors.
	 */
	protected static int[] determineExtremeColors(Color acolor[])
	{
		int i = 0x80000000;
		final int[] ai = new int[2];
		for (int j = 0; j < (acolor.length - 1); j++)
		{
			for (int k = j + 1; k < acolor.length; k++)
			{
				int l = distance(acolor[j], acolor[k]);
				if (l > i)
				{
					i = l;
					ai[0] = j;
					ai[1] = k;
				}
			}
		}
		
		return ai;
	}
	
	/**
	 * Calculates a bitmask based on the proximity of colors to specific reference points.<br>
	 * This method compares each color in {@code acolor} against four calculated intermediate colors.<br>
	 * It determines which of the four references is closest for every input color.<br>
	 * The result is stored as a bitmask where each pair of bits represents one index.
	 * @param acolor An array of {@code Color} objects to be processed.
	 * @param ai An array of indices used to select the primary reference colors from {@code acolor}.
	 * @return A {@code long} value representing the calculated bitmask.
	 */
	protected static long computeBitMask(Color[] acolor, int[] ai)
	{
		final Color[] acolor1 =
		{
			null,
			null,
			new Color(),
			new Color()
		};
		
		acolor1[0] = acolor[ai[0]];
		acolor1[1] = acolor[ai[1]];
		if (acolor1[0].equals(acolor1[1]))
		{
			return 0L;
		}
		
		final int r0 = acolor1[0].r;
		final int g0 = acolor1[0].g;
		final int b0 = acolor1[0].b;
		final int r1 = acolor1[1].r;
		final int g1 = acolor1[1].g;
		final int b1 = acolor1[1].b;
		
		acolor1[2].r = ((2 * r0) + r1 + 1) / 3;
		acolor1[2].g = ((2 * g0) + g1 + 1) / 3;
		acolor1[2].b = ((2 * b0) + b1 + 1) / 3;
		acolor1[3].r = (r0 + (2 * r1) + 1) / 3;
		acolor1[3].g = (g0 + (2 * g1) + 1) / 3;
		acolor1[3].b = (b0 + (2 * b1) + 1) / 3;
		
		long l = 0L;
		for (int i = 0; i < acolor.length; i++)
		{
			int j = 0x7fffffff;
			int k = 0;
			for (int i1 = 0; i1 < acolor1.length; i1++)
			{
				int j1 = distance(acolor[i], acolor1[i1]);
				if (j1 < j)
				{
					j = j1;
					k = i1;
				}
			}
			
			l |= k << (i * 2);
		}
		
		return l;
	}
	
	/**
	 * Converts a {@code Color} object into a 16-bit RGB565 pixel value.<br>
	 * This method reduces the color depth for use in specific image formats.
	 * @param color The {@code Color} object to convert.
	 * @return The resulting 16-bit integer representing the pixel in {@code 565} format.
	 */
	protected static int getPixel565(Color color)
	{
		final int i = color.r >> 3;
		final int j = color.g >> 2;
		final int k = color.b >> 3;
		return (i << 11) | (j << 5) | k;
	}
	
	/**
	 * Converts a 16-bit RGB565 integer into a {@code Color} object.<br>
	 * This method extracts the red, green, and blue components from the input value.
	 * @param i The 16-bit color value in RGB565 format.
	 * @return A new {@code Color} object representing the extracted values.
	 */
	protected static Color getColor565(int i)
	{
		final Color color = new Color();
		color.r = (int) (i & 63488L) >> 11;
		color.g = (int) (i & 2016L) >> 5;
		color.b = (int) (i & 31L);
		return color;
	}
	
	/**
	 * Converts an array of integers into an array of {@code Color} objects.<br>
	 * This method extracts the red, green, and blue components from 24-bit color values.
	 * @param ai An array of integers representing colors in 888 format.
	 * @return A new array of {@code Color} objects.
	 */
	protected static Color[] getColors888(int ai[])
	{
		final Color[] acolor = new Color[ai.length];
		for (int i = 0; i < ai.length; i++)
		{
			acolor[i] = new Color();
			acolor[i].r = (int) (ai[i] & 0xff0000L) >> 16;
			acolor[i].g = (int) (ai[i] & 65280L) >> 8;
			acolor[i].b = (int) (ai[i] & 255L);
		}
		
		return acolor;
	}
	
	/**
	 * Calculates the squared distance between two {@code Color} objects.<br>
	 * This method uses the RGB values to determine how different the colors are.
	 * @param color The first color to compare.
	 * @param color1 The second color to compare.
	 * @return The sum of the squared differences of the red, green, and blue components.
	 */
	protected static int distance(Color color, Color color1)
	{
		return ((color1.r - color.r) * (color1.r - color.r)) + ((color1.g - color.g) * (color1.g - color.g)) + ((color1.b - color.b) * (color1.b - color.b));
	}
}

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
package org.l2jmobius.tools.editor.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamReader;

import org.l2jmobius.tools.editor.model.SkillMetadataIndex;
import org.l2jmobius.tools.editor.model.SkillMetadataRecord;

/**
 * Shares per-file skill metadata between offline editors and reparses only XML files whose metadata changed on disk. <br>
 * Root entries are bounded and full XML text is not retained here; recently edited source text remains bounded by {@link FileSnapshotCache}.
 * @author BazookaRpm
 */
public final class SkillMetadataCache
{
	private static final int MAX_ROOTS = 4;
	private static final Map<Path, RootEntry> CACHE = new LinkedHashMap<>(8, 0.75f, true)
	{
		private static final long serialVersionUID = 1L;
		
		@Override
		protected boolean removeEldestEntry(Map.Entry<Path, RootEntry> eldest)
		{
			return size() > MAX_ROOTS;
		}
	};
	
	private SkillMetadataCache()
	{
	}
	
	public static synchronized SkillMetadataIndex load(Path skillRoot) throws Exception
	{
		final Path normalizedRoot = normalizeRoot(skillRoot);
		final RootEntry rootEntry = refreshRoot(normalizedRoot);
		final List<SkillMetadataRecord> records = new ArrayList<>();
		int cachedFileCount = 0;
		int parsedFileCount = 0;
		for (Path file : rootEntry._paths)
		{
			final BasicFileAttributes attributes = Files.readAttributes(file, BasicFileAttributes.class);
			FileEntry fileEntry = rootEntry._files.get(file);
			if ((fileEntry != null) && fileEntry.matches(attributes))
			{
				cachedFileCount++;
			}
			else
			{
				fileEntry = new FileEntry(attributes.size(), attributes.lastModifiedTime().toMillis(), parseFile(file));
				rootEntry._files.put(file, fileEntry);
				parsedFileCount++;
			}
			
			records.addAll(fileEntry._records);
		}
		
		return new SkillMetadataIndex(records, rootEntry._paths.size(), cachedFileCount, parsedFileCount);
	}
	
	public static synchronized List<Path> getXmlFiles(Path skillRoot) throws IOException
	{
		final RootEntry rootEntry = refreshRoot(normalizeRoot(skillRoot));
		return Collections.unmodifiableList(new ArrayList<>(rootEntry._paths));
	}
	
	public static synchronized List<SkillMetadataRecord> loadFile(Path skillRoot, Path file) throws Exception
	{
		final Path normalizedRoot = normalizeRoot(skillRoot);
		final Path normalizedFile = file.toAbsolutePath().normalize();
		if (!normalizedFile.startsWith(normalizedRoot))
		{
			throw new IllegalArgumentException("Skill XML is outside the configured skill root: " + normalizedFile);
		}
		
		RootEntry rootEntry = CACHE.get(normalizedRoot);
		if ((rootEntry == null) || !rootEntry._paths.contains(normalizedFile))
		{
			rootEntry = refreshRoot(normalizedRoot);
		}
		
		if (!rootEntry._paths.contains(normalizedFile))
		{
			throw new IllegalArgumentException("Skill XML is not part of the configured skill root: " + normalizedFile);
		}
		
		final BasicFileAttributes attributes = Files.readAttributes(normalizedFile, BasicFileAttributes.class);
		FileEntry fileEntry = rootEntry._files.get(normalizedFile);
		if ((fileEntry == null) || !fileEntry.matches(attributes))
		{
			fileEntry = new FileEntry(attributes.size(), attributes.lastModifiedTime().toMillis(), parseFile(normalizedFile));
			rootEntry._files.put(normalizedFile, fileEntry);
		}
		
		return fileEntry._records;
	}
	
	public static synchronized void invalidate(Path skillRoot)
	{
		if (skillRoot != null)
		{
			CACHE.remove(skillRoot.toAbsolutePath().normalize());
		}
	}
	
	private static Path normalizeRoot(Path skillRoot)
	{
		if (skillRoot == null)
		{
			throw new IllegalArgumentException("A skill root path is required.");
		}
		
		return skillRoot.toAbsolutePath().normalize();
	}
	
	private static RootEntry refreshRoot(Path root) throws IOException
	{
		final List<Path> paths = collectXmlFiles(root);
		final RootEntry previous = CACHE.get(root);
		final Map<Path, FileEntry> files = new LinkedHashMap<>();
		if (previous != null)
		{
			for (Path path : paths)
			{
				final FileEntry entry = previous._files.get(path);
				if (entry != null)
				{
					files.put(path, entry);
				}
			}
		}
		
		final RootEntry refreshed = new RootEntry(paths, files);
		CACHE.put(root, refreshed);
		return refreshed;
	}
	
	private static List<SkillMetadataRecord> parseFile(Path file) throws Exception
	{
		final List<SkillMetadataRecord> records = new ArrayList<>();
		final XMLInputFactory factory = createFactory();
		try (InputStream input = Files.newInputStream(file))
		{
			final XMLStreamReader reader = factory.createXMLStreamReader(input);
			try
			{
				int depth = 0;
				while (reader.hasNext())
				{
					final int event = reader.next();
					if (event == XMLStreamConstants.START_ELEMENT)
					{
						depth++;
						if ((depth == 2) && "skill".equals(reader.getLocalName()))
						{
							final String idValue = attribute(reader, "id");
							final String name = attribute(reader, "name");
							if ((idValue == null) || idValue.isBlank())
							{
								continue;
							}
							
							final int id = parseInt(idValue, "skill id", file);
							final int minLevel = parseOptionalInt(attribute(reader, "fromLevel"), 1, "skill fromLevel", file);
							final String toLevelValue = attribute(reader, "toLevel");
							final String levelsValue = attribute(reader, "levels");
							int maxLevel = minLevel;
							if ((toLevelValue != null) && !toLevelValue.isBlank())
							{
								maxLevel = parseInt(toLevelValue, "skill toLevel", file);
							}
							else if ((levelsValue != null) && !levelsValue.isBlank())
							{
								maxLevel = parseInt(levelsValue, "skill levels", file);
							}
							
							if (maxLevel < minLevel)
							{
								maxLevel = minLevel;
							}
							
							records.add(new SkillMetadataRecord(id, (name == null) || name.isBlank() ? "Skill " + id : name, minLevel, maxLevel, file));
						}
					}
					else if (event == XMLStreamConstants.END_ELEMENT)
					{
						depth--;
					}
				}
			}
			finally
			{
				reader.close();
			}
		}
		
		return Collections.unmodifiableList(records);
	}
	
	private static XMLInputFactory createFactory()
	{
		final XMLInputFactory factory = XMLInputFactory.newFactory();
		setProperty(factory, XMLInputFactory.SUPPORT_DTD, Boolean.FALSE);
		setProperty(factory, "javax.xml.stream.isSupportingExternalEntities", Boolean.FALSE);
		return factory;
	}
	
	private static void setProperty(XMLInputFactory factory, String name, Object value)
	{
		try
		{
			factory.setProperty(name, value);
		}
		catch (IllegalArgumentException e)
		{
			// Optional parser property; source access remains local-file only.
		}
	}
	
	private static String attribute(XMLStreamReader reader, String name)
	{
		for (int index = 0; index < reader.getAttributeCount(); index++)
		{
			if (name.equals(reader.getAttributeLocalName(index)))
			{
				return reader.getAttributeValue(index);
			}
		}
		
		return null;
	}
	
	private static int parseOptionalInt(String value, int defaultValue, String field, Path file)
	{
		return ((value == null) || value.isBlank()) ? defaultValue : parseInt(value, field, file);
	}
	
	private static int parseInt(String value, String field, Path file)
	{
		try
		{
			return Integer.parseInt(value);
		}
		catch (NumberFormatException e)
		{
			throw new IllegalArgumentException("Invalid " + field + " '" + value + "' in " + file, e);
		}
	}
	
	private static List<Path> collectXmlFiles(Path root) throws IOException
	{
		final List<Path> files = new ArrayList<>();
		Files.walkFileTree(root, new SimpleFileVisitor<Path>()
		{
			@Override
			public FileVisitResult visitFile(Path file, BasicFileAttributes attributes)
			{
				if (file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".xml"))
				{
					files.add(file.toAbsolutePath().normalize());
				}
				
				return FileVisitResult.CONTINUE;
			}
		});
		Collections.sort(files, new Comparator<Path>()
		{
			@Override
			public int compare(Path first, Path second)
			{
				return first.toString().compareToIgnoreCase(second.toString());
			}
		});
		
		return Collections.unmodifiableList(files);
	}
	
	private static final class RootEntry
	{
		private final List<Path> _paths;
		private final Map<Path, FileEntry> _files;
		
		private RootEntry(List<Path> paths, Map<Path, FileEntry> files)
		{
			_paths = paths;
			_files = files;
		}
	}
	
	private static final class FileEntry
	{
		private final long _size;
		private final long _lastModified;
		private final List<SkillMetadataRecord> _records;
		
		private FileEntry(long size, long lastModified, List<SkillMetadataRecord> records)
		{
			_size = size;
			_lastModified = lastModified;
			_records = records;
		}
		
		private boolean matches(BasicFileAttributes attributes)
		{
			return (_size == attributes.size()) && (_lastModified == attributes.lastModifiedTime().toMillis());
		}
	}
}

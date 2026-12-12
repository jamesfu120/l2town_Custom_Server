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
package org.l2jmobius.tools.editor.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Immutable skill metadata snapshot with O(1) lookup by skill ID and cache statistics.
 * @author BazookaRpm
 */
public final class SkillMetadataIndex
{
	private final List<SkillMetadataRecord> _records;
	private final Map<Integer, SkillMetadataRecord> _recordsById;
	private final int _fileCount;
	private final int _cachedFileCount;
	private final int _parsedFileCount;
	
	public SkillMetadataIndex(List<SkillMetadataRecord> records, int fileCount, int cachedFileCount, int parsedFileCount)
	{
		_records = Collections.unmodifiableList(new ArrayList<>(records));
		final Map<Integer, SkillMetadataRecord> byId = new LinkedHashMap<>();
		for (SkillMetadataRecord record : _records)
		{
			byId.put(record.getId(), record);
		}
		
		_recordsById = Collections.unmodifiableMap(byId);
		_fileCount = fileCount;
		_cachedFileCount = cachedFileCount;
		_parsedFileCount = parsedFileCount;
	}
	
	public List<SkillMetadataRecord> getRecords()
	{
		return _records;
	}
	
	public SkillMetadataRecord get(int skillId)
	{
		return _recordsById.get(skillId);
	}
	
	public int size()
	{
		return _recordsById.size();
	}
	
	public int getFileCount()
	{
		return _fileCount;
	}
	
	public int getCachedFileCount()
	{
		return _cachedFileCount;
	}
	
	public int getParsedFileCount()
	{
		return _parsedFileCount;
	}
}

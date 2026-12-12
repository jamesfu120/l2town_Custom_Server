=============================================================================
GEODATA AND PATHNODE GUIDE
=============================================================================

Contents
	1 - What is geodata
	2 - What are pathnodes
	3 - Why we use them
	4 - Files in this folder
	5 - Server configuration
	6 - Map Extractor
		a - Requirements
		b - Starting it
		c - Step by step
		d - Command line
	7 - Installing the files
	8 - Troubleshooting


=============================================================================
1 - What is geodata
=============================================================================

Geodata is the server's copy of the world's ground and walls.

The game client knows the world as 3D maps, the server does not.
Without geodata the server only knows X, Y and Z positions, so players and monsters walk through walls, shoot through mountains and fall through bridges.

Geodata cuts every map region into cells of 16 x 16 game units.
Each cell stores:
* the ground height, one entry per floor (a cell under a bridge has two floors, the ground and the bridge deck),
* in which of the four directions (north, south, west, east) a creature may leave the cell.

The server uses it for:
* movement, creatures stop at walls and follow the ground height,
* line of sight, no attacks or spells through walls,
* falling, spawning and drop positions on the real ground,
* pathfinding, finding a way around obstacles.

One file per map region, named XX_YY.l2j (for example 22_22.l2j).


=============================================================================
2 - What are pathnodes
=============================================================================

Pathnodes are a ready-made road network built once from geodata, the way the retail server does it.

* Each node is a point on walkable ground.
* Each node links to up to 8 neighbours it can reach in a straight line.
* Open ground gets one node per 256 x 256 unit section, ground near walls and obstacles gets finer nodes, floors above each other get their own nodes.

All nodes of the world are stored in one file, world.pn.


=============================================================================
3 - Why we use them
=============================================================================

When a creature cannot walk straight to its target, the server searches for a way around.

Geodata cell search (PathFinding = 2)
* Searches the 16 unit cells directly, no extra files needed.
* Finds detailed paths, but one search can visit thousands of cells.

Pathnode search (PathFinding = 1 or 3)
* Searches the much coarser node network instead of the cells.
* A search visits far fewer points, so it costs far less CPU, which matters when many monsters chase players at once.
* Follows the retail rules: the closest reachable nodes around both ends, the retail search order and a limited search size.
* Needs world.pn, built from the same geodata the server loads, the server builds it on start when it is missing.
* With PathFinding = 3 the geodata cell search takes over when the pathnode search finds no route.

Geodata stays required in every mode, pathnodes only replace the search.


=============================================================================
4 - Files in this folder
=============================================================================

XX_YY.l2j	Geodata of one map region.
world.pn	Pathnode network of the whole world (optional).


=============================================================================
5 - Server configuration
=============================================================================

File: config/GeoEngine.ini

PathFinding
	0 = Disabled
	1 = Enabled using the world pathnode file, retail search only.
	2 = Enabled using geodata cells at runtime.
	3 = Enabled using the world pathnode file, geodata cells when no pathnode route is found.
	Default: 2

GeoDataPath
	Folder with the XX_YY.l2j files and world.pn.
	Default: ./data/geodata/

At startup the server loads every XX_YY.l2j file it finds and logs how many regions were loaded.
Regions without a file have no geodata.
When no region loads at all, pathfinding is switched off.

With PathFinding = 1 or 3 the server loads world.pn after the geodata.
When world.pn is missing, the server builds it from the loaded geodata on start, which can take a while the first time.


=============================================================================
6 - Map Extractor
=============================================================================

The Map Extractor builds geodata straight from your game client, so it always matches the client version you play.


-----------------------------------------------------------------------------
a - Requirements
-----------------------------------------------------------------------------

* A game client of the same chronicle as the server.
* The client folder must contain the "maps", "textures" and "staticmeshes" folders, doors and water zones only need "maps".
* Java installed and the JAVA_HOME environment variable set.
* Memory: the launchers start the tool with 8 GB (-Xmx8g).
* Disk space for the output files.


-----------------------------------------------------------------------------
b - Starting it
-----------------------------------------------------------------------------

Dashboard (recommended)
	Start Dashboard.vbs (Windows) or Dashboard.sh (Linux) in the server root and open the Map Extractor page.

Standalone window
	Start game/MapExtractor.vbs (Windows) or game/MapExtractor.sh (Linux) without arguments.


-----------------------------------------------------------------------------
c - Step by step (Dashboard)
-----------------------------------------------------------------------------

1. Source configuration
	Client folder		The game client folder.
	Reference geodata	Optional, existing geodata used only for comparisons. Leave it empty.
	Output folder		Where the files are written. Empty means game/data/geodata of this server.
	Detect			Reads the client, finds its regions and map variants, selects every region and checks the folders.

2. Extraction scope (hover a checkbox to see what it does)
	Geodata		Builds the XX_YY.l2j files.
	Pathnode	Builds world.pn from the .l2j files in the output folder. Tick Geodata too when the folder has no geodata yet.
	Doors		Writes door positions to doors/XX_YY.xml.
	Water zones	Writes water zones to water/XX_YY.xml.
	Map variant	Some clients carry more than one map set (for example Classic maps). Leave it on the standard set unless your server uses the other one.

3. Region selection
	Detect or Scan Client lists the regions the client has.
	Pick regions on the region grid, by X / Y range, or with a preset: All, World, Aden, Giran or Dion.
	Preview shows the selection on the mini map.

4. Execution
	Validate Paths		Checks the folders and lists anything missing.
	Start Extraction	Builds the selected regions.
	Stop			Stops the run safely.
	Save Configuration	Keeps your settings for next time.

5. Progress and Output
	Shows the progress and the log of every region.
	Export Report		Saves a summary of the run.
	Open Output Folder	Opens the folder with the results.

A full world takes a while, every region is built from the client's 3D data.
Regions that fail are listed in the log and the report.


-----------------------------------------------------------------------------
d - Command line
-----------------------------------------------------------------------------

Run from the game folder, MapExtractor.sh or MapExtractor.vbs take the same arguments.

Build every region of a client:
	MapExtractor <clientFolder> <outputFolder>

Options for the full build:
	--doors		also write door XML
	--water		also write water zone XML
	--nogeodata	skip the .l2j files
	--classic	use the Classic map set

Build one region into a file:
	MapExtractor <clientFolder> 22_22 --build 22_22.l2j


=============================================================================
7 - Installing the files
=============================================================================

1. Stop the game server.
2. Put the XX_YY.l2j files (and world.pn) into this folder, or into the folder set by GeoDataPath.
3. Set PathFinding in config/GeoEngine.ini.
4. Start the game server and check the log for the number of loaded regions.

Always rebuild world.pn after you change or replace geodata, an old world.pn can lead creatures into walls.

Door and water XML files are written for review, compare them with the server data before you use them.


=============================================================================
8 - Troubleshooting
=============================================================================

"Client maps directory was not found."
	The client folder is wrong, pick the folder that contains "maps".

"Client textures directory was not found..." or "Client staticmeshes directory was not found..."
	Geodata needs the full client, doors and water zones work without these folders.

"Output folder is not writable."
	Pick another folder or start the tool with enough rights.

Server log shows 0 loaded regions
	The files are not in GeoDataPath or are not named XX_YY.l2j.
	Pathfinding is switched off until regions load.

Monsters walk through walls
	Geodata is missing for that region or PathFinding is 0.

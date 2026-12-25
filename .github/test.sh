mkdir -p shots srv/mods run; ROOT=$PWD
cd srv
curl -sSfLo i.jar https://maven.minecraftforge.net/net/minecraftforge/forge/26.2-65.1.10/forge-26.2-65.1.10-installer.jar
java -jar i.jar --installServer > install.log 2>&1
cp ../build/libs/*.jar mods/; echo eula=true > eula.txt
printf 'online-mode=false\nlevel-type=minecraft\\:flat\nspawn-monsters=false\nspawn-protection=0\nview-distance=5\ngamemode=survival\ndifficulty=normal\n' > server.properties
[ -f run.sh ] || echo 'java -Xmx2G -jar forge-*-shim.jar nogui' > run.sh
mkfifo in; (tail -f /dev/null > in &) ; bash run.sh nogui < in > ../shots/server.log 2>&1 &
cd $ROOT
cat > run/options.txt <<'O'
skipMultiplayerWarning:true
onboardAccessibility:false
pauseOnLostFocus:false
tutorialStep:none
chatVisibility:2
renderDistance:5
guiScale:2
maxFps:20
narrator:0
soundCategory_master:0.0
O
sed -i "s/register('client')/register('client') { args '--quickPlayMultiplayer', 'localhost:25565', '--username', 'Dev', '--width', '1100', '--height', '640' }/" build.gradle
export DISPLAY=:9 LIBGL_ALWAYS_SOFTWARE=1
Xvfb :9 -screen 0 1100x640x24 +extension GLX > /dev/null 2>&1 & sleep 2
openbox > /dev/null 2>&1 &
gradle runClient --no-configuration-cache > shots/client.log 2>&1 &
c() { echo "$1" > srv/in; sleep "${2:-0.3}"; }
s() { import -window root "shots/$1.png"; }
for i in $(seq 1 90); do sleep 5; grep -q "Dev.*joined the game" shots/server.log && break; done
s 00_join; sleep 12

c 'op Dev'; c 'time set noon'; c 'gamerule minecraft:advance_time false'; c 'difficulty normal'; c 'gamerule minecraft:natural_health_regeneration false'; c 'kill @e[type=!player]'
xdotool mousemove 550 330
hu() { c "summon minecraft:husk 0.5 -60 $1 {NoAI:1b,PersistenceRequired:1b,Tags:[\"$3\"],Rotation:[$2f,0f],attributes:[{id:\"minecraft:max_health\",base:200}],Health:200}" .1; }
hp() { c "say == $1" .1; c 'execute as @e[type=!player,type=!item] run data get entity @s Health' .3; c 'data get entity Dev Health' .3; }
at() { c "tp Dev 0.5 -60 0.5 0 ${1:-5}" .5; }
rst() { c 'kill @e[type=!player]' .3; c 'kill @e[type=item]' .1; c 'effect give Dev minecraft:instant_health 1 5 true' .2; }
# trident
rst; at 12; hu 1.4 180 a; hu 3 180 b; hu 4.6 180 c; hu 7.5 180 d
c 'item replace entity Dev weapon.mainhand with minecraft:trident' 2; s 01_trident
xdotool click 1; sleep .12; s 02_stab; sleep .2; s 03_stab; sleep 1; hp 'trident: 3 hits, last one too far'
xdotool key F5; sleep 1; xdotool click 1; sleep .15; s 04_stab_back; sleep 1; xdotool key F5; xdotool key F5; sleep .5
rst; at 5; hu 9 180 a; xdotool mousedown 3; sleep 1; s 05_aim; xdotool mouseup 3; sleep 1.5; s 06_thrown; hp 'trident thrown'
# knives
for k in wooden stone copper iron golden diamond netherite; do c "item replace entity Dev weapon.mainhand with betterweapons:${k}_knife" 1.2; s 1_$k; done
c 'item replace entity Dev weapon.mainhand with betterweapons:diamond_knife' 1
c 'attribute Dev minecraft:attack_damage get'; c 'attribute Dev minecraft:attack_speed get'
rst; at 20; hu 3.2 180 a; sleep 1; xdotool click 1; sleep .6; hp 'knife too far (2.4 away)'
rst; at 20; hu 1.8 180 a; sleep 1; xdotool click 1; sleep .6; hp 'knife front'
rst; at 20; hu 1.8 0 a; sleep 1; s 19_behind; xdotool click 1; sleep .15; s 19_behind_b; sleep .6; hp 'knife behind'
c 'item replace entity Dev weapon.mainhand with minecraft:air'
# shields
for k in copper golden iron diamond netherite spike ender; do
  rst; at 0; c "item replace entity Dev weapon.offhand with betterweapons:${k}_shield" 1.2; s 2_${k}_a
  xdotool mousedown 3; sleep .8; s 2_${k}_b; xdotool key F5; xdotool key F5; sleep .7; s 2_${k}_front; xdotool key F5; sleep .3
  hu 2.5 180 a; sleep .3; c 'damage Dev 6 minecraft:mob_attack by @e[type=husk,limit=1]' .5; hp "$k shield hit"; c 'data get entity @e[type=husk,limit=1] Pos' .2
  [ $k = copper ] && { c 'summon minecraft:lightning_bolt 0.5 -60 0.5' 2; hp 'copper lightning'; }
  [ $k = netherite ] && { c 'fill 0 -60 0 0 -60 0 minecraft:lava' 3; hp 'netherite lava'; s 2_netherite_lava; c 'fill -5 -60 -5 5 -59 5 minecraft:air'; }
  rst; c 'summon minecraft:vindicator 0.5 -60 3 {NoAI:1b,Rotation:[180f,0f],equipment:{mainhand:{id:"minecraft:iron_axe",count:1}}}' .3; c 'damage Dev 6 minecraft:mob_attack by @e[type=vindicator,limit=1]' .4; s 2_${k}_axe; hp "$k axe 1"
  c 'damage Dev 1 minecraft:mob_attack by @e[type=vindicator,limit=1]' .4; hp "$k axe 2 (less health = turned off)"; c 'data get entity Dev equipment.offhand' .2
  xdotool mouseup 3; sleep 5.5
done
rst; at 0; xdotool mousedown 3; c 'summon minecraft:skeleton 0.5 -60 9 {PersistenceRequired:1b,equipment:{mainhand:{id:"minecraft:bow",count:1},head:{id:"minecraft:iron_helmet",count:1}}}' 4; s 3_arrow; sleep 3; hp 'ender arrow'; sleep 3;  hp 'ender arrow'; xdotool mouseup 3
rst; c 'difficulty peaceful'; c 'clear Dev'
for k in wooden stone copper iron golden diamond netherite; do c "give Dev betterweapons:${k}_knife" .1; done; c 'give Dev minecraft:trident'
for k in copper golden iron diamond netherite spike ender; do c "give Dev betterweapons:${k}_shield" .1; done
sleep 1; xdotool key e; sleep 1; s 40_inv; xdotool mousemove 550 366; sleep .7; s 41_tip; xdotool mousemove 586 462; sleep .7; s 42_tip; xdotool key e; sleep 1
c 'recipe give Dev *'; c 'gamemode creative Dev' 1; c 'enchant Dev minecraft:sharpness 1' .5
c 'fill 0 -60 4 2 -58 4 minecraft:stone'
c stop 5
grep -nE "betterweapons|ERROR|xception" shots/client.log | grep -v "Cache miss" | head -80

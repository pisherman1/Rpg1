package com.rpg1.ui

import com.rpg1.core.CharClass
import com.rpg1.core.Gender
import com.rpg1.core.MonsterType
import com.rpg1.core.Race
import com.rpg1.core.art.Sprite
import com.rpg1.core.art.Sprites
import com.rpg1.render.HeroArt

/** Pixel data of the text sprites for the Canvas UI (portraits, turn order, fallback map). */
object SpriteStore {
    private val cache = HashMap<String, IntArray>()

    private fun pixels(key: String, make: () -> IntArray): IntArray = cache.getOrPut(key, make)

    fun get(sprite: Sprite) = pixels(sprite.name) { sprite.pixels() }

    fun hero(race: Race, cls: CharClass, gender: Gender = Gender.MALE): IntArray =
        pixels("hero_${cls.name}_${race.name}_${gender.name}") { HeroArt.pixels(race, cls, gender) }

    fun heroScale(race: Race) = HeroArt.scale(race)

    fun monster(type: MonsterType): IntArray = get(
        when (type) {
            MonsterType.GIANT_RAT -> Sprites.GIANT_RAT
            MonsterType.KOBOLD -> Sprites.KOBOLD
            MonsterType.GOBLIN -> Sprites.GOBLIN
            MonsterType.SKELETON -> Sprites.SKELETON
            MonsterType.ZOMBIE -> Sprites.ZOMBIE
            MonsterType.ORC -> Sprites.ORC
            MonsterType.GNOLL -> Sprites.GNOLL
            MonsterType.GHOUL -> Sprites.GHOUL
            MonsterType.BUGBEAR -> Sprites.BUGBEAR
            MonsterType.OGRE -> Sprites.OGRE
        },
    )
}

package me.khol.carcassonne

import me.khol.carcassonne.tiles.Tiles
import me.khol.carcassonne.tiles.basicTileset
import me.khol.carcassonne.tiles.cropsTileset
import me.khol.carcassonne.tiles.innsTileset
import me.khol.carcassonne.tiles.riverTileset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

internal class TileTest {

    private val tiles = listOf(basicTileset, riverTileset, innsTileset, cropsTileset)
        .flatMap { it.tileCounts }
        .map { it.tile }

    @Test
    fun `tile edges are taken from the elements`() {
        assertEquals(
            expected = Tile.Edges(
                top = Tile.Edge.City,
                right = Tile.Edge.Road,
                bottom = Tile.Edge.Field,
                left = Tile.Edge.Road,
            ),
            actual = Tiles.Basic.D.tile.edges,
        )
        assertEquals(
            expected = Tile.Edges(
                top = Tile.Edge.City,
                right = Tile.Edge.River,
                bottom = Tile.Edge.Road,
                left = Tile.Edge.River,
            ),
            actual = Tiles.River.BB6F2.edges,
        )
    }

    @Test
    fun `a tile with a city and a road on the same side cannot be created`() {
        assertFailsWith<IllegalArgumentException> {
            Tile(
                name = "Invalid",
                elements = elements {
                    city { top }
                    road { top + bottom }
                },
            )
        }
    }

    @Test
    fun `a tile with two roads on the same side cannot be created`() {
        assertFailsWith<IllegalArgumentException> {
            Tile(
                name = "Invalid",
                elements = elements {
                    road { top + left }
                    road { top + right }
                },
            )
        }
    }

    @Test
    fun `fields touch every tile side except the city ones`() {
        tiles.forEach { tile ->
            val fields = tile.elements.getElements(Element.Field)

            mapOf(
                tile.edges.top to Element.Field { top },
                tile.edges.right to Element.Field { right },
                tile.edges.bottom to Element.Field { bottom },
                tile.edges.left to Element.Field { left },
            ).forEach { (edge, side) ->
                when (edge) {
                    Tile.Edge.City -> assertTrue(fields.noneContainsAny(side.positions), "Tile ${tile.name}")
                    Tile.Edge.Field -> assertTrue(fields.anyContainsAll(side.positions), "Tile ${tile.name}")
                    Tile.Edge.Road,
                    Tile.Edge.River -> side.positions.forEach { half ->
                        assertTrue(fields.anyContainsAll(half), "Tile ${tile.name}")
                    }
                }
            }
        }
    }

    @Test
    fun `no two fields share a tile half side`() {
        tiles.forEach { tile ->
            val positions = tile.elements.getElements(Element.Field).flatten()

            assertEquals(positions.distinct(), positions, "Tile ${tile.name}")
        }
    }
}

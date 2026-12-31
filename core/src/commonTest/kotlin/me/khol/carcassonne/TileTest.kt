package me.khol.carcassonne

import me.khol.carcassonne.tiles.Tiles
import me.khol.carcassonne.tiles.basicTileset
import me.khol.carcassonne.tiles.cropsTileset
import me.khol.carcassonne.tiles.innsTileset
import me.khol.carcassonne.tiles.riverTileset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

internal class TileTest {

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
    fun `every tile of the tilesets can be created`() {
        listOf(basicTileset, riverTileset, innsTileset, cropsTileset)
            .flatMap { it.tileCounts }
            .forEach { it.tile }
    }

    @Test
    fun `a tile with a city and a road on the same side cannot be created`() {
        val exception = assertFailsWith<IllegalArgumentException> {
            Tile(
                name = "Invalid",
                elements = elements {
                    city { top }
                    road { top + bottom }
                    field { right + bottomRight }
                    field { left + bottomLeft }
                },
            )
        }

        assertEquals("Tile Invalid has more than one element at Top", exception.message)
    }

    @Test
    fun `a tile with two roads on the same side cannot be created`() {
        val exception = assertFailsWith<IllegalArgumentException> {
            Tile(
                name = "Invalid",
                elements = elements {
                    road { top + left }
                    road { top + right }
                    field { all }
                },
            )
        }

        assertEquals("Tile Invalid has more than one element at Top", exception.message)
    }

    @Test
    fun `a tile with a side half that no field touches cannot be created`() {
        val exception = assertFailsWith<IllegalArgumentException> {
            Tile(
                name = "Invalid",
                elements = elements {
                    road { top + bottom }
                    field { topLeft + left + bottomLeft }
                    field { topRight + right }
                },
            )
        }

        assertEquals("Tile Invalid must have 1 field(s) at BottomRight, but has 0", exception.message)
    }

    @Test
    fun `a tile with a field on a city side cannot be created`() {
        val exception = assertFailsWith<IllegalArgumentException> {
            Tile(
                name = "Invalid",
                elements = elements {
                    city { top }
                    field { all }
                },
            )
        }

        assertEquals("Tile Invalid must have 0 field(s) at TopLeft, but has 1", exception.message)
    }

    @Test
    fun `a tile with two fields on the same side half cannot be created`() {
        val exception = assertFailsWith<IllegalArgumentException> {
            Tile(
                name = "Invalid",
                elements = elements {
                    field { all }
                    field { topLeft }
                },
            )
        }

        assertEquals("Tile Invalid must have 1 field(s) at TopLeft, but has 2", exception.message)
    }
}

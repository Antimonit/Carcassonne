package me.khol.carcassonne

data class Tile(
    val name: String,
    val elements: Elements,
) {

    val edges: Edges = Edges(
        top = edgeAt(ElementPosition.Edge.Top),
        right = edgeAt(ElementPosition.Edge.Right),
        bottom = edgeAt(ElementPosition.Edge.Bottom),
        left = edgeAt(ElementPosition.Edge.Left),
    )

    private fun edgeAt(position: ElementPosition.Edge): Edge {
        val cities = elements[Element.City].count { position in it.positions }
        val roads = elements[Element.Road].count { position in it.positions }
        val rivers = elements[Element.River].count { position in it.positions }
        require(cities + roads + rivers <= 1) {
            "Tile $name has more than one element at $position"
        }
        return when {
            cities == 1 -> Edge.City
            roads == 1 -> Edge.Road
            rivers == 1 -> Edge.River
            else -> Edge.Field
        }
    }

    enum class Edge {
        Field,
        Road,
        City,
        River,
    }

    data class Edges(
        val top: Edge,
        val right: Edge,
        val bottom: Edge,
        val left: Edge,
    )
}

fun Tile.Edges.rotate(rotation: Rotation): Tile.Edges =
    when (rotation) {
        Rotation.ROTATE_0 -> Tile.Edges(top = top, right = right, bottom = bottom, left = left)
        Rotation.ROTATE_90 -> Tile.Edges(top = left, right = top, bottom = right, left = bottom)
        Rotation.ROTATE_180 -> Tile.Edges(top = bottom, right = left, bottom = top, left = right)
        Rotation.ROTATE_270 -> Tile.Edges(top = right, right = bottom, bottom = left, left = top)
    }

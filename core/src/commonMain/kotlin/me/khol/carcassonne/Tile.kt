package me.khol.carcassonne

data class Tile(
    val name: String,
    val elements: Elements,
) {

    val edges: Edges = Edges(
        top = elements.edgeAt(ElementPosition.Edge.Top),
        right = elements.edgeAt(ElementPosition.Edge.Right),
        bottom = elements.edgeAt(ElementPosition.Edge.Bottom),
        left = elements.edgeAt(ElementPosition.Edge.Left),
    )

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

private fun Elements.edgeAt(position: ElementPosition.Edge): Tile.Edge =
    when {
        this[Element.City].any { position in it.positions } -> Tile.Edge.City
        this[Element.Road].any { position in it.positions } -> Tile.Edge.Road
        this[Element.River].any { position in it.positions } -> Tile.Edge.River
        // The Field edge is defined by the absence of any other edge element
        else -> Tile.Edge.Field
    }

fun Tile.Edges.rotate(rotation: Rotation): Tile.Edges =
    when (rotation) {
        Rotation.ROTATE_0 -> Tile.Edges(top = top, right = right, bottom = bottom, left = left)
        Rotation.ROTATE_90 -> Tile.Edges(top = left, right = top, bottom = right, left = bottom)
        Rotation.ROTATE_180 -> Tile.Edges(top = bottom, right = left, bottom = top, left = right)
        Rotation.ROTATE_270 -> Tile.Edges(top = right, right = bottom, bottom = left, left = top)
    }

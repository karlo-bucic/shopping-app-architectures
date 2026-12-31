package io.github.karlobucic.shopping.core.data.model

/**
 * Unit of an item's quantity. Units of the same [kind] can be converted
 * into each other, because [size] says how many of the smallest unit they hold.
 */
enum class ItemUnit(val symbol: String, val kind: Kind, val size: Int) {
    PIECE("kom", Kind.COUNT, 1),
    GRAM("g", Kind.WEIGHT, 1),
    DECAGRAM("dag", Kind.WEIGHT, 10),
    KILOGRAM("kg", Kind.WEIGHT, 1_000),
    MILLILITER("ml", Kind.VOLUME, 1),
    DECILITER("dl", Kind.VOLUME, 100),
    LITER("l", Kind.VOLUME, 1_000),
    PACK("pak", Kind.PACKAGE, 1),
    ;

    enum class Kind { COUNT, WEIGHT, VOLUME, PACKAGE }
}

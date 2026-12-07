package pt.umaia.cesto.data

import pt.umaia.cesto.data.model.Produto
/* dados só para as pré-visualizações (@Preview). a app lê os produtos da Firebase */

object ProdutosFalsos {
    val lista = listOf(
        Produto("p01", "Leite Meio-Gordo 1L", 0.89, "Laticínios", "Leite UHT meio-gordo, embalagem de 1 litro.", "🥛", false),
        Produto("p05", "Pão de Forma 500g", 1.39, "Padaria", "Pão de forma fatiado, ideal para tostas.", "🍞", true),
        Produto("p07", "Bananas (kg)", 1.19, "Frutas e Legumes", "Bananas da Madeira, preço ao quilo.", "🍌", false),
        Produto("p11", "Arroz Carolino 1kg", 1.29, "Mercearia", "Arroz carolino, ideal para arroz de pato.", "🍚", true),
        Produto("p15", "Água Mineral 6×1,5L", 1.99, "Bebidas", "Pack de 6 garrafas de água mineral natural.", "💧", false),
    )
}
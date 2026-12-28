package pt.umaia.cesto.data

const val OUTROS = "Outros"

// a ordem de quem ainda não escolheu a sua
val CATEGORIAS = listOf(
    "Frutas e Legumes", "Padaria", "Talho e Peixaria", "Laticínios", "Mercearia",
    "Bebidas", "Congelados", "Higiene e Bebé", "Limpeza", OUTROS,
)

// as que faltam vão para o fim, para nenhum produto ficar escondido
fun comTodas(ordem: List<String>, doCatalogo: Collection<String> = emptyList()): List<String> =
    (ordem + CATEGORIAS + doCatalogo).distinct()

// troca com a vizinha: -1 sobe, 1 desce
fun mover(ordem: List<String>, categoria: String, passo: Int): List<String> {
    val de = ordem.indexOf(categoria)
    val para = de + passo
    if (de == -1 || para !in ordem.indices) return ordem
    return ordem.toMutableList().apply { add(para, removeAt(de)) }
}

fun categoriaDe(produtoId: String, escolhidas: Map<String, String>, catalogo: Map<String, String>): String =
    escolhidas[produtoId] ?: catalogo[produtoId]?.ifEmpty { null } ?: OUTROS

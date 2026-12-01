package com.vintedwear.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import java.util.Locale

// ---------- Couleurs ----------
val Teal = Color(0xFF0E8A93)
val TealSoft = Color(0xFFE0F4F5)
val Coral = Color(0xFFFF7A59)
val Bg = Color(0xFFF5F9FA)
val Ink = Color(0xFF1B2A41)

// ---------- Données ----------
data class User(val name: String, val email: String, val password: String)
data class Item(
    val id: Int, val title: String, val brand: String, val size: String, val condition: String,
    val price: Double, val gender: String, val emoji: String, val seller: String
)

val SEED = listOf(
    Item(1, "Robe d'été fleurie", "Zara", "M", "Très bon état", 35.0, "Femme", "👗", "Sarra"),
    Item(2, "Jean slim bleu", "Levi's", "L", "Bon état", 45.0, "Homme", "👖", "Karim"),
    Item(3, "Veste en cuir", "Mango", "S", "Neuf", 120.0, "Femme", "🧥", "Lina"),
    Item(4, "Chemise blanche", "H&M", "M", "Très bon état", 25.0, "Homme", "👔", "Ahmed"),
    Item(5, "Baskets blanches", "Nike", "42", "Bon état", 90.0, "Homme", "👟", "Yassine"),
    Item(6, "Sac à main beige", "Bershka", "Unique", "Neuf", 60.0, "Femme", "👜", "Ines"),
    Item(7, "Pull en laine", "Pull&Bear", "L", "Très bon état", 40.0, "Homme", "🧶", "Mehdi"),
    Item(8, "Écharpe douce", "Stradivarius", "Unique", "Neuf", 18.0, "Femme", "🧣", "Rim"),
)

fun dt(v: Double): String = String.format(Locale.US, "%.2f DT", v)

class AppState {
    val users = mutableStateListOf(User("Rym", "rym@exemple.com", "123456"))
    var current by mutableStateOf<User?>(null)
    val items = mutableStateListOf<Item>().apply { addAll(SEED) }
    val favs = mutableStateListOf<Int>()
    val cart = mutableStateListOf<Int>()
    var recip by mutableStateOf("")
    var phone by mutableStateOf("")
    var address by mutableStateOf("")
    var payCard by mutableStateOf(false)
    var nextId = 100

    fun item(id: Int): Item? = items.firstOrNull { it.id == id }
    fun subtotal(): Double = cart.sumOf { item(it)?.price ?: 0.0 }
    fun fee(): Double = if (cart.isEmpty()) 0.0 else 1.5
    fun total(): Double = subtotal() + fee()
    fun toggleFav(id: Int) { if (favs.contains(id)) favs.remove(id) else favs.add(id) }
}

// ---------- Activity ----------
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Teal, background = Bg, surface = Color.White)) {
                VintedWearApp()
            }
        }
    }
}

@Composable
fun VintedWearApp() {
    val nav = rememberNavController()
    val st = remember { AppState() }
    NavHost(nav, startDestination = "login") {
        composable("login") { LoginScreen(st, nav) }
        composable("signup") { SignupScreen(st, nav) }
        composable("home") { HomeScreen(st, nav) }
        composable("favs") { FavsScreen(st, nav) }
        composable("sell") { SellScreen(st, nav) }
        composable("cart") { CartScreen(st, nav) }
        composable("profile") { ProfileScreen(st, nav) }
        composable("detail/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) { entry ->
            DetailScreen(st, nav, entry.arguments?.getInt("id") ?: 0)
        }
        composable("checkout") { CheckoutScreen(st, nav) }
        composable("payment") { PaymentScreen(st, nav) }
    }
}

fun NavHostController.tab(route: String) = navigate(route) {
    popUpTo("home")
    launchSingleTop = true
}

// ---------- Composants communs ----------
@Composable
fun Field(label: String, value: String, password: Boolean = false, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) }, singleLine = true,
        shape = RoundedCornerShape(12.dp),
        visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Teal, focusedLabelColor = Teal,
            focusedContainerColor = Color.White, unfocusedContainerColor = Color.White
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun BigButton(text: String, outlined: Boolean = false, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val m = modifier.fillMaxWidth().height(50.dp)
    if (outlined) {
        OutlinedButton(onClick = onClick, modifier = m, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Teal)) {
            Text(text, color = Teal, fontWeight = FontWeight.Bold)
        }
    } else {
        Button(onClick = onClick, modifier = m, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Teal)) {
            Text(text, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun TabScaffold(st: AppState, nav: NavHostController, route: String, content: @Composable (PaddingValues) -> Unit) {
    val colors = NavigationBarItemDefaults.colors(
        selectedIconColor = Teal, selectedTextColor = Teal, indicatorColor = TealSoft
    )
    val tabs: List<Triple<String, String, ImageVector>> = listOf(
        Triple("home", "Accueil", Icons.Default.Home),
        Triple("favs", "Favoris", Icons.Default.Favorite),
        Triple("sell", "Vendre", Icons.Default.Add),
        Triple("cart", "Panier", Icons.Default.ShoppingCart),
        Triple("profile", "Profil", Icons.Default.Person),
    )
    Scaffold(containerColor = Bg, bottomBar = {
        NavigationBar(containerColor = Color.White) {
            tabs.forEach { t ->
                NavigationBarItem(
                    selected = route == t.first, onClick = { nav.tab(t.first) }, colors = colors,
                    icon = {
                        if (t.first == "cart") {
                            BadgedBox(badge = { if (st.cart.isNotEmpty()) Badge { Text("${st.cart.size}") } }) {
                                Icon(t.third, t.second)
                            }
                        } else Icon(t.third, t.second)
                    },
                    label = { Text(t.second, fontSize = 11.sp) }
                )
            }
        }
    }, content = content)
}

@Composable
fun ItemCard(st: AppState, item: Item, onClick: () -> Unit) {
    val fav = st.favs.contains(item.id)
    Card(
        modifier = Modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)
    ) {
        Column(Modifier.padding(8.dp)) {
            Box(Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(10.dp)).background(TealSoft)) {
                Text(item.emoji, fontSize = 52.sp, modifier = Modifier.align(Alignment.Center))
                IconButton(onClick = { st.toggleFav(item.id) }, modifier = Modifier.align(Alignment.TopEnd)) {
                    Icon(if (fav) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = if (fav) Coral else Ink)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(item.title, fontWeight = FontWeight.Bold, color = Ink, maxLines = 1, fontSize = 14.sp)
            Text("${item.brand} · ${item.size}", fontSize = 12.sp, color = Color.Gray)
            Text(item.condition, fontSize = 11.sp, color = Color.Gray)
            Text(dt(item.price), color = Teal, fontWeight = FontWeight.Bold)
        }
    }
}

// ---------- Connexion ----------
@Composable
fun LoginScreen(st: AppState, nav: NavHostController) {
    var email by remember { mutableStateOf("") }
    var pw by remember { mutableStateOf("") }
    var err by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().background(Bg).padding(28.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        Text("👗👔", fontSize = 44.sp)
        Text("Vinted Wear", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Teal)
        Text("Vendez et achetez des vêtements Homme & Femme", color = Ink)
        Spacer(Modifier.height(20.dp))
        Field("E-mail", email) { email = it }
        Spacer(Modifier.height(10.dp))
        Field("Mot de passe", pw, true) { pw = it }
        if (err.isNotEmpty()) Text(err, color = Color(0xFFD32F2F), modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(18.dp))
        BigButton("Se connecter") {
            val u = st.users.firstOrNull { it.email.equals(email.trim(), true) && it.password == pw }
            if (u == null) err = "E-mail ou mot de passe incorrect" else {
                st.current = u
                nav.navigate("home") { popUpTo("login") { inclusive = true } }
            }
        }
        TextButton(onClick = { nav.navigate("signup") }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Pas de compte ? Créer un compte", color = Teal, fontWeight = FontWeight.Bold)
        }
        Text("Test : rym@exemple.com / 123456", color = Color.Gray, fontSize = 12.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

// ---------- Inscription ----------
@Composable
fun SignupScreen(st: AppState, nav: NavHostController) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var pw by remember { mutableStateOf("") }
    var pw2 by remember { mutableStateOf("") }
    var err by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().background(Bg).padding(28.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Rejoindre Vinted Wear", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(16.dp))
        Field("Nom complet", name) { name = it }
        Spacer(Modifier.height(10.dp))
        Field("E-mail", email) { email = it }
        Spacer(Modifier.height(10.dp))
        Field("Mot de passe", pw, true) { pw = it }
        Spacer(Modifier.height(10.dp))
        Field("Confirmer le mot de passe", pw2, true) { pw2 = it }
        if (err.isNotEmpty()) Text(err, color = Color(0xFFD32F2F), modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(18.dp))
        BigButton("Créer mon compte") {
            when {
                name.isBlank() || email.isBlank() || pw.isBlank() -> err = "Remplissez tous les champs"
                !email.contains("@") -> err = "E-mail invalide"
                pw.length < 6 -> err = "Mot de passe : 6 caractères minimum"
                pw != pw2 -> err = "Les mots de passe ne correspondent pas"
                st.users.any { it.email.equals(email.trim(), true) } -> err = "Cet e-mail existe déjà"
                else -> {
                    val u = User(name.trim(), email.trim(), pw)
                    st.users.add(u); st.current = u
                    nav.navigate("home") { popUpTo("login") { inclusive = true } }
                }
            }
        }
        TextButton(onClick = { nav.popBackStack() }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Déjà inscrit ? Connexion", color = Teal, fontWeight = FontWeight.Bold)
        }
    }
}

// ---------- Accueil ----------
@Composable
fun HomeScreen(st: AppState, nav: NavHostController) {
    var q by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf("Tous") }
    TabScaffold(st, nav, "home") { pad ->
        Column(Modifier.fillMaxSize().padding(pad)) {
            Column(
                Modifier.fillMaxWidth()
                    .background(Teal, RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    .padding(20.dp)
            ) {
                Text("Salut ${st.current?.name ?: ""} 👋", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Trouvez votre prochain look", color = Color(0xFFCDEFF1), fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                TextField(
                    value = q, onValueChange = { q = it }, placeholder = { Text("Rechercher un article ou une marque") },
                    singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White, unfocusedContainerColor = Color.White,
                        focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent
                    )
                )
            }
            Row(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Tous", "Femme", "Homme").forEach { c ->
                    FilterChip(
                        selected = cat == c, onClick = { cat = c }, label = { Text(c) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Teal, selectedLabelColor = Color.White)
                    )
                }
            }
            val shown = st.items.filter {
                (cat == "Tous" || it.gender == cat) &&
                    (it.title.contains(q, true) || it.brand.contains(q, true))
            }
            if (shown.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Aucun article trouvé", color = Color.Gray) }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2), contentPadding = PaddingValues(14.dp, 0.dp, 14.dp, 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(shown) { it2 -> ItemCard(st, it2) { nav.navigate("detail/${it2.id}") } }
                }
            }
        }
    }
}

// ---------- Favoris ----------
@Composable
fun FavsScreen(st: AppState, nav: NavHostController) {
    TabScaffold(st, nav, "favs") { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(14.dp)) {
            Text("Mes favoris", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(10.dp))
            val list = st.items.filter { st.favs.contains(it.id) }
            if (list.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Aucun favori pour le moment 💙", color = Color.Gray)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(list) { it2 -> ItemCard(st, it2) { nav.navigate("detail/${it2.id}") } }
                }
            }
        }
    }
}

// ---------- Détail article ----------
@Composable
fun DetailScreen(st: AppState, nav: NavHostController, id: Int) {
    val item = st.item(id)
    Column(Modifier.fillMaxSize().background(Bg).verticalScroll(rememberScrollState())) {
        if (item == null) {
            Text("Article indisponible", modifier = Modifier.padding(24.dp))
            BigButton("Retour", outlined = true, modifier = Modifier.padding(16.dp)) { nav.popBackStack() }
            return@Column
        }
        val inCart = st.cart.contains(id)
        Box(Modifier.fillMaxWidth().height(280.dp).background(TealSoft)) {
            Text(item.emoji, fontSize = 120.sp, modifier = Modifier.align(Alignment.Center))
            TextButton(onClick = { nav.popBackStack() }, modifier = Modifier.align(Alignment.TopStart).padding(8.dp)) {
                Text("← Retour", color = Teal, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = { st.toggleFav(id) }, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                Icon(if (st.favs.contains(id)) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null,
                    tint = if (st.favs.contains(id)) Coral else Ink)
            }
        }
        Column(Modifier.padding(20.dp)) {
            Text(dt(item.price), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Teal)
            Text(item.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(10.dp))
            Text("Marque : ${item.brand}", color = Ink)
            Text("Taille : ${item.size}", color = Ink)
            Text("État : ${item.condition}", color = Ink)
            Text("Catégorie : ${item.gender}", color = Ink)
            Text("Vendeur : ${item.seller}", color = Ink)
            Text("Protection acheteur : 1.50 DT", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
            Spacer(Modifier.height(18.dp))
            if (item.seller == st.current?.name) {
                Text("C'est votre article.", color = Color.Gray)
            } else {
                BigButton(if (inCart) "Déjà dans le panier" else "Ajouter au panier") { if (!inCart) st.cart.add(id) }
                Spacer(Modifier.height(8.dp))
                BigButton("Acheter maintenant", outlined = true) {
                    if (!inCart) st.cart.add(id)
                    nav.navigate("checkout")
                }
            }
        }
    }
}

// ---------- Vendre ----------
@Composable
fun SellScreen(st: AppState, nav: NavHostController) {
    var title by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var size by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Femme") }
    var cond by remember { mutableStateOf("Très bon état") }
    var emoji by remember { mutableStateOf("👗") }
    var err by remember { mutableStateOf("") }
    var ok by remember { mutableStateOf(false) }
    TabScaffold(st, nav, "sell") { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(16.dp).verticalScroll(rememberScrollState())) {
            Text("Vendre un article", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(10.dp))
            Text("Choisir une icône", color = Ink, fontWeight = FontWeight.Bold)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("👗", "👚", "👖", "👔", "🧥", "👟", "👜", "🧣", "🧶", "👠").forEach { e ->
                    Box(
                        Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))
                            .border(2.dp, if (emoji == e) Teal else Color.Transparent, RoundedCornerShape(12.dp))
                            .background(TealSoft).clickable { emoji = e },
                        contentAlignment = Alignment.Center
                    ) { Text(e, fontSize = 24.sp) }
                }
            }
            Spacer(Modifier.height(10.dp))
            Field("Titre", title) { title = it }
            Spacer(Modifier.height(8.dp))
            Field("Marque", brand) { brand = it }
            Spacer(Modifier.height(8.dp))
            Field("Taille (S, M, 42...)", size) { size = it }
            Spacer(Modifier.height(8.dp))
            Field("Prix (DT)", price) { price = it }
            Spacer(Modifier.height(10.dp))
            Text("Catégorie", color = Ink, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Femme", "Homme").forEach { g ->
                    FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(g) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Teal, selectedLabelColor = Color.White))
                }
            }
            Text("État", color = Ink, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Neuf", "Très bon état", "Bon état").forEach { c ->
                    FilterChip(selected = cond == c, onClick = { cond = c }, label = { Text(c, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Teal, selectedLabelColor = Color.White))
                }
            }
            if (err.isNotEmpty()) Text(err, color = Color(0xFFD32F2F), modifier = Modifier.padding(top = 8.dp))
            Spacer(Modifier.height(14.dp))
            BigButton("Publier l'article") {
                val p = price.replace(',', '.').toDoubleOrNull()
                if (title.isBlank() || brand.isBlank() || size.isBlank()) err = "Remplissez tous les champs"
                else if (p == null || p <= 0) err = "Prix invalide"
                else {
                    st.items.add(0, Item(st.nextId++, title.trim(), brand.trim(), size.trim(), cond, p, gender, emoji, st.current?.name ?: "Moi"))
                    title = ""; brand = ""; size = ""; price = ""; err = ""; ok = true
                }
            }
        }
    }
    if (ok) {
        AlertDialog(
            onDismissRequest = { ok = false },
            title = { Text("Article publié ✅") },
            text = { Text("Votre article est maintenant visible dans l'accueil.") },
            confirmButton = { TextButton(onClick = { ok = false; nav.tab("home") }) { Text("Voir", color = Teal, fontWeight = FontWeight.Bold) } }
        )
    }
}

// ---------- Panier ----------
@Composable
fun CartScreen(st: AppState, nav: NavHostController) {
    TabScaffold(st, nav, "cart") { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(16.dp)) {
            Text("Mon panier", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(12.dp))
            if (st.cart.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Votre panier est vide 🛍️", color = Color.Gray)
                }
                BigButton("Découvrir les articles") { nav.tab("home") }
            } else {
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(st.cart.toList()) { id ->
                        val it2 = st.item(id)
                        if (it2 != null) {
                            Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(it2.emoji, fontSize = 34.sp)
                                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                        Text(it2.title, fontWeight = FontWeight.Bold, color = Ink)
                                        Text("${it2.brand} · ${it2.size}", fontSize = 12.sp, color = Color.Gray)
                                        Text(dt(it2.price), color = Teal, fontWeight = FontWeight.Bold)
                                    }
                                    TextButton(onClick = { st.cart.remove(id) }) { Text("Retirer", color = Coral) }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Articles : ${dt(st.subtotal())}", color = Ink)
                Text("Protection acheteur : ${dt(st.fee())}", color = Ink)
                Text("Total : ${dt(st.total())}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Ink,
                    textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
                BigButton("Passer la commande") { nav.navigate("checkout") }
                Spacer(Modifier.height(8.dp))
                BigButton("Vider le panier", outlined = true) { st.cart.clear() }
            }
        }
    }
}

// ---------- Commande ----------
@Composable
fun CheckoutScreen(st: AppState, nav: NavHostController) {
    LaunchedEffect(Unit) { if (st.recip.isEmpty()) st.recip = st.current?.name ?: "" }
    var err by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Bg).padding(16.dp).verticalScroll(rememberScrollState())) {
        Text("Finaliser la commande", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(14.dp).fillMaxWidth()) {
                st.cart.toList().forEach { id ->
                    st.item(id)?.let { Text("${it.title} (${it.size}) — ${dt(it.price)}", color = Ink) }
                }
                Text("Protection acheteur — ${dt(st.fee())}", color = Color.Gray)
            }
        }
        Text("Total : ${dt(st.total())}", fontWeight = FontWeight.Bold, color = Teal,
            textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
        Text("Livraison", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Ink)
        Spacer(Modifier.height(8.dp))
        Field("Nom du destinataire", st.recip) { st.recip = it }
        Spacer(Modifier.height(8.dp))
        Field("Téléphone", st.phone) { st.phone = it }
        Spacer(Modifier.height(8.dp))
        Field("Adresse", st.address) { st.address = it }
        if (err.isNotEmpty()) Text(err, color = Color(0xFFD32F2F), modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(16.dp))
        BigButton("Continuer vers le paiement") {
            if (st.cart.isEmpty()) err = "Votre panier est vide"
            else if (st.recip.isBlank() || st.phone.isBlank() || st.address.isBlank()) err = "Complétez la livraison"
            else nav.navigate("payment")
        }
        Spacer(Modifier.height(8.dp))
        BigButton("Retour", outlined = true) { nav.popBackStack() }
    }
}

// ---------- Paiement ----------
@Composable
fun PaymentScreen(st: AppState, nav: NavHostController) {
    var paid by remember { mutableStateOf<Double?>(null) }
    Column(Modifier.fillMaxSize().background(Bg).padding(16.dp)) {
        Text("Paiement", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(TealSoft).padding(16.dp), contentAlignment = Alignment.Center) {
            Text("À payer : ${dt(st.total())}", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Teal)
        }
        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
            Column(Modifier.padding(8.dp)) {
                Row(Modifier.fillMaxWidth().clickable { st.payCard = false }, verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(!st.payCard, { st.payCard = false }, colors = RadioButtonDefaults.colors(selectedColor = Teal))
                    Text("Paiement à la livraison")
                }
                Row(Modifier.fillMaxWidth().clickable { st.payCard = true }, verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(st.payCard, { st.payCard = true }, colors = RadioButtonDefaults.colors(selectedColor = Teal))
                    Text("Carte bancaire")
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        BigButton("Confirmer") { paid = st.total() }
        Spacer(Modifier.height(8.dp))
        BigButton("Retour", outlined = true) { nav.popBackStack() }
    }
    paid?.let { amount ->
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Commande confirmée 🎉") },
            text = { Text("Merci ${st.current?.name ?: ""} ! Montant : ${dt(amount)}. Les articles achetés sont retirés de la boutique.") },
            confirmButton = {
                TextButton(onClick = {
                    val bought = st.cart.toList()
                    st.items.removeAll { bought.contains(it.id) }
                    st.favs.removeAll { bought.contains(it) }
                    st.cart.clear(); paid = null
                    nav.navigate("home") { popUpTo("home") { inclusive = true } }
                }) { Text("OK", color = Teal, fontWeight = FontWeight.Bold) }
            }
        )
    }
}

// ---------- Profil ----------
@Composable
fun ProfileScreen(st: AppState, nav: NavHostController) {
    TabScaffold(st, nav, "profile") { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(20.dp)) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(80.dp).clip(RoundedCornerShape(40.dp)).background(TealSoft), contentAlignment = Alignment.Center) {
                    Text("🙂", fontSize = 40.sp)
                }
                Spacer(Modifier.height(8.dp))
                Text(st.current?.name ?: "", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text(st.current?.email ?: "", color = Color.Gray)
            }
            Spacer(Modifier.height(16.dp))
            Text("Mes articles en vente", fontWeight = FontWeight.Bold, color = Ink)
            val mine = st.items.filter { it.seller == st.current?.name }
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (mine.isEmpty()) item { Text("Aucun article. Appuyez sur « Vendre » !", color = Color.Gray) }
                items(mine) { m ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(12.dp)) {
                        Row(Modifier.padding(10.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(m.emoji, fontSize = 28.sp)
                            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                Text(m.title, fontWeight = FontWeight.Bold, color = Ink)
                                Text(dt(m.price), color = Teal)
                            }
                            TextButton(onClick = { st.items.remove(m); st.favs.remove(m.id); st.cart.remove(m.id) }) {
                                Text("Supprimer", color = Coral)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            BigButton("Se déconnecter", outlined = true) {
                st.current = null; st.cart.clear()
                nav.navigate("login") { popUpTo(nav.graph.id) { inclusive = true } }
            }
        }
    }
}

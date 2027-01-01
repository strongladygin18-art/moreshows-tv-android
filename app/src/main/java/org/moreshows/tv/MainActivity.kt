package org.moreshows.tv

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.view.KeyEvent
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout

class MainActivity : Activity() {
    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        webView = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            isFocusable = true
            isFocusableInTouchMode = true
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val url = request?.url?.toString() ?: return false
                    return if (url.startsWith("https://www.youtube.com/") ||
                        url.startsWith("https://m.youtube.com/")) {
                        false
                    } else {
                        false
                    }
                }
            }
            loadDataWithBaseURL("https://catalog.moreshows.local/", catalogHtml(), "text/html", "UTF-8", null)
        }
        setContentView(webView)
        webView.requestFocus()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (::webView.isInitialized && event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> {
                    webView.evaluateJavascript("(function(){var v=document.querySelector('video');if(v){v.paused?v.play():v.pause();}})();", null)
                    return true
                }
                KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN,
                KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT,
                KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER,
                KeyEvent.KEYCODE_NUMPAD_ENTER -> if (!webView.hasFocus()) webView.requestFocus()
            }
        }
        return super.dispatchKeyEvent(event)
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack()
        else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::webView.isInitialized) webView.destroy()
        super.onDestroy()
    }

    private fun catalogHtml() = """
<!doctype html>
<html lang="ru"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<style>
*{box-sizing:border-box}body{margin:0;background:#10131d;color:#f6f7fb;font-family:Arial,sans-serif}
header{padding:30px 4vw 18px;background:linear-gradient(110deg,#202944,#111522)}
.brand{font-size:14px;letter-spacing:5px;color:#ffca55;font-weight:bold}.heading{font-size:38px;font-weight:800;margin:8px 0}
.sub{color:#b9c1d3;font-size:17px}.tools{display:flex;gap:14px;padding:22px 4vw;align-items:center;flex-wrap:wrap}
input{background:#242b3d;color:white;border:2px solid #53617c;border-radius:12px;padding:15px 18px;font-size:19px;width:min(560px,90vw);outline:none}
input:focus,button:focus,a:focus,.tile:focus{outline:4px solid #ffca55;outline-offset:3px}
.filters{display:flex;gap:9px;flex-wrap:wrap}.filter{border:1px solid #58647c;background:#20283a;color:#e9edf7;padding:11px 16px;border-radius:22px;font-size:15px}
.filter.active{background:#ffca55;color:#171923;border-color:#ffca55}
main{padding:4px 4vw 45px}.count{color:#aab4c8;margin:0 0 16px;font-size:15px}
.grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(230px,1fr));gap:16px}
.tile{min-height:145px;text-align:left;background:linear-gradient(140deg,#29344d,#1a2030);border:1px solid #3c4964;border-radius:16px;padding:20px;color:white;cursor:pointer}
.tile .tag{font-size:12px;color:#ffca55;text-transform:uppercase;letter-spacing:1.5px}.tile h2{font-size:21px;line-height:1.25;margin:13px 0 8px}.tile p{color:#bac4d7;margin:0;font-size:14px}
.note{margin:24px 4vw;padding:16px 18px;border-left:3px solid #ffca55;background:#1a2030;color:#c5ccda;line-height:1.5}
#detail{display:none;position:fixed;inset:0;background:#0d111b;z-index:5;overflow:auto;padding:5vh 7vw}
#detail h2{font-size:34px;margin:12px 0}.desc{max-width:850px;color:#c3cada;font-size:19px;line-height:1.6}
.action{display:inline-block;margin:12px 12px 0 0;padding:15px 20px;border-radius:10px;background:#ffca55;color:#161922;text-decoration:none;font-weight:bold}
.secondary{background:#303a50;color:#fff}.close{position:absolute;right:5vw;top:4vh;background:#303a50;color:white;border:0;border-radius:9px;padding:12px 18px;font-size:17px}
.empty{color:#aab4c8;font-size:20px;padding:30px 0}
@media(max-width:600px){.heading{font-size:28px}.grid{grid-template-columns:1fr 1fr}.tile h2{font-size:17px}}
</style></head><body>
<header><div class="brand">DISCOVERY • TLC</div><div class="heading">Каталог TLC</div><div class="sub">Находи любимые шоу и ищи доступные выпуски на русском</div></header>
<div class="tools"><input id="search" type="search" placeholder="Найти шоу по названию…" autocomplete="off">
<div class="filters" id="filters"></div></div>
<main><div class="count" id="count"></div><div class="grid" id="grid"></div></main>
<div class="note">Каталог содержит описания передач. Кнопка просмотра ведёт к поиску официальных материалов TLC на YouTube. Бесплатная доступность и наличие полной серии зависят от публикации правообладателя.</div>
<section id="detail"><button class="close" onclick="closeDetail()">← Назад к каталогу</button><div class="brand">TLC • КАРТОЧКА ШОУ</div><h2 id="dtitle"></h2><p class="desc" id="ddesc"></p><a class="action" id="watch" target="_blank" rel="noopener">Найти видео TLC</a><a class="action secondary" id="clips" target="_blank" rel="noopener">Искать фрагменты и выпуски</a></section>
<script>
const shows=[
{t:"Виза невесты. Виза жениха",c:"Отношения",d:"Реалити о международных парах, которые пытаются построить отношения и пройти путь к совместной жизни."},
{t:"Доктор Прыщик",c:"Медицина",d:"Медицинское реалити о дерматологе и пациентах, обращающихся за помощью с необычными проблемами кожи."},
{t:"Аномалии тела",c:"Медицина",d:"Документальные истории людей с редкими особенностями и сложными медицинскими ситуациями."},
{t:"Оденься к свадьбе",c:"Стиль",d:"Будущие невесты выбирают свадебные платья и готовятся к одному из главных событий в жизни."},
{t:"Лицевые доктора",c:"Медицина",d:"Истории пациентов и специалистов, работающих со сложными заболеваниями и особенностями лица."},
{t:"Большая семейка Болдуин",c:"Семья",d:"Повседневная жизнь большой семьи, отношения, воспитание детей и семейные перемены."},
{t:"Жить непросто людям маленького роста!",c:"Семья",d:"Семейное реалити о повседневных задачах, отношениях и важных событиях в жизни людей маленького роста."},
{t:"7 маленьких Джонстонов",c:"Семья",d:"Истории семьи Джонстонов, их детей, семейных традиций и повседневных приключений."},
{t:"Король кондитеров",c:"Еда",d:"Работа кондитерской семьи, большие заказы, необычные торты и семейный бизнес."},
{t:"Добро пожаловать в Платвиль",c:"Семья",d:"Реалити о большой семье Плат, взрослении детей и изменениях в семейной жизни."},
{t:"Сестры-жены",c:"Семья",d:"Семейное реалити о сложных отношениях, быте и переменах в большой семье."},
{t:"Моя жизнь весом 600 фунтов",c:"Медицина",d:"Документальные истории людей, которые пытаются изменить образ жизни и справиться с серьёзными проблемами веса."},
{t:"Сестры весом 1000 фунтов",c:"Семья",d:"История сестёр, их отношений, здоровья и попыток изменить свою жизнь."},
{t:"Добро пожаловать в Платвиль",c:"Семья",d:"Семейное реалити о взрослении, отношениях и переменах."},
{t:"Босс на кухне",c:"Еда",d:"Кулинарная программа с рецептами, домашней едой и семейными историями."}
,
{t:"90 Day Fiancé",c:"Отношения",d:"Международные пары и отношения на расстоянии."},
{t:"90 Day Fiancé: Before the 90 Days",c:"Отношения",d:"Пары знакомятся до решения о переезде."},
{t:"90 Day Fiancé: Happily Ever After?",c:"Отношения",d:"Продолжение историй пар после свадьбы."},
{t:"90 Day Fiancé: The Other Way",c:"Отношения",d:"Американцы переезжают в другие страны ради любви."},
{t:"90 Day: The Single Life",c:"Отношения",d:"Участники снова ищут любовь."},
{t:"90 Day: The Last Resort",c:"Отношения",d:"Пары пытаются разобраться в отношениях."},
{t:"90 Day Diaries",c:"Отношения",d:"Личные новости участников франшизы."},
{t:"90 Day Fiancé: Pillow Talk",c:"Отношения",d:"Участники комментируют эпизоды."},
{t:"90 Day: Hunt for Love",c:"Отношения",d:"Реалити о поиске отношений."},
{t:"Match Me Abroad",c:"Отношения",d:"Одинокие люди ищут любовь за границей."},
{t:"Unexpected",c:"Семья",d:"Истории молодых родителей и их семей."},
{t:"I Love a Mama's Boy",c:"Отношения",d:"Отношения мужчин, матерей и партнёров."},
{t:"You, Me & My Ex",c:"Отношения",d:"Непростые отношения с бывшими партнёрами."},
{t:"Forbidden Love",c:"Отношения",d:"Пары сталкиваются с семейными и культурными различиями."},
{t:"The Family Chantel",c:"Семья",d:"Семейные отношения и конфликты."},
{t:"Darcey & Stacey",c:"Семья",d:"Жизнь сестёр и их личные отношения."},
{t:"My Big Fat Fabulous Life",c:"Семья",d:"Жизнь, отношения и перемены Уитни."},
{t:"Little People, Big World",c:"Семья",d:"Жизнь семьи Ролофф."},
{t:"The Little Couple",c:"Семья",d:"Семейная жизнь и воспитание детей."},
{t:"sMothered",c:"Семья",d:"Необычайно близкие отношения матерей и дочерей."},
{t:"Extreme Sisters",c:"Семья",d:"Истории сестёр с очень тесной связью."},
{t:"I Am Jazz",c:"Семья",d:"История взросления и семейной жизни."},
{t:"I Am Shauna Rae",c:"Семья",d:"Самостоятельная жизнь молодой женщины."},
{t:"The Blended Bunch",c:"Семья",d:"Большая объединённая семья и её повседневность."},
{t:"Return to Amish",c:"Семья",d:"Люди из общины амишей осваиваются в современном мире."},
{t:"Breaking Amish",c:"Семья",d:"Молодые люди покидают общину амишей."},
{t:"Toddlers & Tiaras",c:"Семья",d:"Детские конкурсы красоты и их участники."},
{t:"Jon & Kate Plus 8",c:"Семья",d:"Жизнь родителей восьмерых детей."},
{t:"OutDaughtered",c:"Семья",d:"Семья воспитывает пятерых дочерей."},
{t:"Sweet Home Sextuplets",c:"Семья",d:"Повседневная жизнь семьи с шестью малышами."},
{t:"My Strange Addiction",c:"Медицина",d:"Люди рассказывают о необычных привычках."},
{t:"My Feet Are Killing Me",c:"Медицина",d:"Врачи помогают пациентам с проблемами стоп."},
{t:"Untold Stories of the E.R.",c:"Медицина",d:"Необычные случаи из отделения неотложной помощи."},
{t:"Hoarding: Buried Alive",c:"Медицина",d:"Люди пытаются справиться с патологическим накопительством."},
{t:"Dangerously Obese",c:"Медицина",d:"Истории людей, меняющих жизнь и здоровье."},
{t:"Save My Skin",c:"Медицина",d:"Дерматолог помогает пациентам с заболеваниями кожи."},
{t:"Body Bizarre",c:"Медицина",d:"Истории людей с редкими особенностями организма."},
{t:"The Bad Foot Clinic",c:"Медицина",d:"Специалисты помогают пациентам с заболеваниями стоп."},
{t:"Take My Tumor",c:"Медицина",d:"Пациенты обращаются за помощью к хирургам."},
{t:"Stuck",c:"Медицина",d:"Необычные медицинские случаи."},
{t:"About Face",c:"Медицина",d:"Истории людей и специалистов в области лица."},
{t:"ER: Caught on Camera",c:"Медицина",d:"События в отделениях скорой помощи."},
{t:"Bad Hair Day",c:"Стиль",d:"Специалисты помогают исправить проблемы с волосами."},
{t:"Say Yes to the Dress: Atlanta",c:"Стиль",d:"Невесты выбирают свадебные платья в Атланте."},
{t:"Say Yes to the Dress: England",c:"Стиль",d:"Британские невесты выбирают платья."},
{t:"Say Yes to the Dress: Australia",c:"Стиль",d:"Австралийские невесты выбирают платья."},
{t:"I Found the Gown",c:"Стиль",d:"Поиск свадебных платьев по доступной цене."},
{t:"Randy to the Rescue",c:"Стиль",d:"Стилист помогает невестам найти образ."},
{t:"America's Worst Tattoos",c:"Стиль",d:"Истории татуировок, которые хотят исправить."},
{t:"Next Great Baker",c:"Еда",d:"Кондитеры соревнуются за звание лучшего."},
{t:"DC Cupcakes",c:"Еда",d:"Работа кондитерской и создание капкейков."},
{t:"The Great Food Truck Race",c:"Еда",d:"Команды соревнуются на мобильных кухнях."},
{t:"Kitchen Boss",c:"Еда",d:"Домашние рецепты и семейная кухня."},
{t:"Extreme Cheapskates",c:"Семья",d:"Необычные способы экономии."},
{t:"Long Island Medium",c:"Семья",d:"Реалити о жизни медиума и её семьи."},
{t:"Long Lost Family",c:"Семья",d:"Люди пытаются найти потерянных родственников."},
{t:"Who Do You Think You Are?",c:"Семья",d:"Знаменитости исследуют историю своей семьи."},
{t:"My Big Fat American Gypsy Wedding",c:"Семья",d:"Свадьбы и традиции американских цыганских семей."},
{t:"Four Weddings",c:"Стиль",d:"Невесты оценивают свадьбы друг друга."},
{t:"Trading Spaces",c:"Стиль",d:"Соседи меняют интерьер комнат друг друга."},
{t:"Suddenly Amish",c:"Семья",d:"Люди знакомятся с жизнью общины амишей."},
{t:"Baylen Out Loud",c:"Семья",d:"Повседневная жизнь и отношения молодой женщины."},
{t:"1000-lb Roomies",c:"Семья",d:"Две подруги работают над изменениями в своей жизни."}
];
const cats=["Все","Отношения","Семья","Медицина","Стиль","Еда"];let active="Все";
function render(){
 const q=document.getElementById("search").value.trim().toLocaleLowerCase("ru");
 const items=shows.filter(s=>(active==="Все"||s.c===active)&&(s.t.toLocaleLowerCase("ru").includes(q)||s.d.toLocaleLowerCase("ru").includes(q)));
 document.getElementById("count").textContent="Найдено шоу: "+items.length;
 document.getElementById("grid").innerHTML=items.map((s)=>'<button class="tile" onclick="openShow('+shows.indexOf(s)+')"><div class="tag">'+s.c+'</div><h2>'+s.t+'</h2><p>Открыть описание и найти видео →</p></button>').join("")||'<div class="empty">Ничего не найдено. Попробуй другое название.</div>';
}
document.getElementById("filters").innerHTML=cats.map(c=>'<button class="filter '+(c===active?'active':'')+'" onclick="setCat(\''+c+'\')">'+c+'</button>').join("");
function setCat(c){active=c;document.querySelectorAll(".filter").forEach(b=>b.classList.toggle("active",b.textContent===c));render()}
function openShow(i){const s=shows[i];document.getElementById("dtitle").textContent=s.t;document.getElementById("ddesc").textContent=s.d;const q=encodeURIComponent(s.t+" TLC на русском");document.getElementById("watch").href="https://www.youtube.com/results?search_query="+q+"+TLC+официальный";document.getElementById("clips").href="https://www.youtube.com/results?search_query="+q;document.getElementById("detail").style.display="block";document.getElementById("detail").scrollTop=0}
function closeDetail(){document.getElementById("detail").style.display="none"}
document.getElementById("search").addEventListener("input",render);render();
</script></body></html>
    """.trimIndent()
}

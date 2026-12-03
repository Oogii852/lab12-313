# Лаборатори №12: Загварт суурилсан тест ба мини model checker

**F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)**

- Овог нэр: Бямбажавын Отгонсүх
- Оюутны код: B242270021

### Орчин

```text
openjdk version "25.0.5.1" 2026-11-17
OpenJDK Runtime Environment (build 25.0.5.1+2-1-26.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 25.0.5.1+2-1-26.04.1-Ubuntu, mixed mode, sharing)
[1mApache Maven 3.9.12[m
Maven home: /usr/share/maven
Java version: 25.0.5.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-25-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "7.0.0-43-generic", arch: "amd64", family: "unix"
```

Тест ажиллуулах: `mvn clean test`. Бүх нотолгоо `results/` хавтсанд.

## Хэсэг A: FSM (Mermaid)

Төлөв: `IDLE`, `READY`, `SOLD_OUT`. Шилжилт 13 (IDLE 4, READY 5, SOLD_OUT 4) + эхлэлийн 2.
Шошго: `event [guard] / activity (буцаах утга)`. Өөр рүүгээ буцах (үл тоомсорлох) шилжилтүүдийг ч оруулсан.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs += n (true)

    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / зоос буцаана, hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана (true)
    READY --> READY : refill(n) [n > 0] / gumballs += n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs += n (true)
```

`refill(n)` [n ≤ 0] нь аль ч төлөвт өөрчлөлтгүй, `false` буцаана (хүснэгтийн 14-р мөр).

## Хэсэг B: Шилжилтийн 100% хамралт

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| 0a | [*] | new GumballMachine(n) | n > 0 | IDLE | `t00a_init_positive_goesToIdle` |
| 0b | [*] | new GumballMachine(n) | n == 0 | SOLD_OUT | `t00b_init_zero_goesToSoldOut` |
| 1 | IDLE | insertCoin | — | READY | `t01_idle_insertCoin_goesToReady` |
| 2 | IDLE | ejectCoin | — | IDLE (false) | `t02_idle_ejectCoin_ignored` |
| 3 | IDLE | turnCrank | — | IDLE (false) | `t03_idle_turnCrank_ignored` |
| 4 | IDLE | refill(n) | n > 0 | IDLE | `t04_idle_refill_staysIdle` |
| 5 | READY | insertCoin | — | READY (false) | `t05_ready_insertCoin_ignored` |
| 6 | READY | ejectCoin | — | IDLE | `t06_ready_ejectCoin_goesToIdle` |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | `t07_ready_turnCrank_manyLeft_goesToIdle` |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `t08_ready_turnCrank_lastOne_goesToSoldOut` |
| 9 | READY | refill(n) | n > 0 | READY | `t09_ready_refill_staysReady` |
| 10 | SOLD_OUT | insertCoin | — | SOLD_OUT (false) | `t10_soldOut_insertCoin_returned` |
| 11 | SOLD_OUT | ejectCoin | — | SOLD_OUT (false) | `t11_soldOut_ejectCoin_ignored` |
| 12 | SOLD_OUT | turnCrank | — | SOLD_OUT (false) | `t12_soldOut_turnCrank_ignored` |
| 13 | SOLD_OUT | refill(n) | n > 0 | IDLE | `t13_soldOut_refill_goesToIdle` |
| 14 | дурын | refill(n) | n ≤ 0 | өөрчлөлтгүй (false) | `t14_any_refillNonPositive_noChange` |

Үр дүн (`results/mvn-test-B.txt`): **Tests run: 16, Failures: 0, Errors: 0** — бүгд ногоон.

**Юу батлав, юу баталж чадахгүй вэ?** Тестүүд загварын шилжилт бүр (эхлэлийн 2 + 13 + refill(n ≤ 0)) дор хаяж нэг удаа
ажиллаж, очих төлөв, буцаах утга, үлдэгдэл/dispensed спецификацитай таарч байгааг баталж байна. Гэвч тест бүр зөвхөн өөрийн
assert хийсэн талбаруудыг шалгадаг: 8-р тест төлөв, үлдэгдлийг шалгасан боловч `hasCoin`-ийг шалгаагүй тул энэ шатанд алдаа
«харагдсангүй». Мөн шилжилтийн хамралт нь шилжилтүүдийн ДАРААЛЛЫГ болон инвариантууд үргэлж үнэн эсэхийг баталж чадахгүй.

## Хэсэг C: Мини bounded model checker

`src/test/java/mn/edu/must/sqat/ExplorerTest.java` — JUnit тест. Event: `insertCoin, ejectCoin, turnCrank, refill(2)`;
гүнийг 0, 1, …, 5 гэж өсгөж (iterative deepening) хайна; эхний бохь {0, 1, 3}. Дараалал бүрийн төгсгөлд I1–I3-г шалгаж,
зөрчлийг тоолно, эхний олдсон (= хамгийн богино) сөрөг жишээг хадгална, хайлтыг зогсоохгүй.

Үр дүн (`results/checker-bug.txt`, BUILD FAILURE):

- Нийт гүйцэтгэл (хоосон дараалал орсон): **4095**
- Шалгасан хоосон биш дараалал: **4092**
- Зөрчилтэй дараалал: **196**
- **Хамгийн богино сөрөг жишээ:** эхний бохь = 1, дараалал = `[insertCoin, turnCrank]` (урт 2), зөрчсөн инвариант **I3**
  (`hasCoin ⇔ state == READY`): төгсгөлд `state=SOLD_OUT, hasCoin=true, gumballs=0`.

**Яагаад Хэсэг B алдсан бэ?** Яг энэ дараалал бол B-гийн 8-р шилжилт (`t08_ready_turnCrank_lastOne_goesToSoldOut`) —
тест шилжилтийг ажиллуулсан ч зөвхөн төлөв, үлдэгдэл, dispensed-ийг assert хийсэн, `hasCoin`-ийг шалгаагүй.
Шилжилтийн хамралт «шилжилт ажилласан» гэдгийг хэмждэг болохоос «ажилласны дараа бүх талбар зөв» гэдгийг биш.
Checker харин шилжилт бүрийн дараах БҮХ инвариантыг шалгадаг тул тестэд бичигдээгүй талбарын алдааг барьсан.

## Хэсэг D: Засвар ба дахин баталгаажуулалт

**Алдаа:** `turnCrank()` нь сүүлчийн бохийг гаргаж `SOLD_OUT` руу шилжихдээ `hasCoin` талбарыг `false` болгохоо «мартсан» —
`hasCoin = false` зөвхөн `gumballs > 0` (IDLE) салбарт байсан.

**Регресс тест (засварын өмнө, D1 commit):** сөрөг жишээг `GumballMachineTest.regression_lastGumball_mustClearCoin` болгон нэмсэн.
`results/mvn-test-regression-red.txt`: **Tests run: 17, Failures: 1** — регресс тест УЛААН (BUILD FAILURE).

**Засвар (D2 commit, `src/main`-ийг өөрчилсөн цорын ганц commit):**

```diff
     public boolean turnCrank() {
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;   // засвар: зоос аль ч салбарт зарцуулагдана (I3)
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
         }
         return true;
     }
```

**Засварын дараа:**

- `results/checker-clean.txt`: нийт гүйцэтгэл **4095**, шалгасан дараалал **4092**, зөрчилтэй дараалал **0** — гүн 5 хүртэл зөрчилгүй.
- `results/mvn-test-final.txt`: **Tests run: 18, Failures: 0, Errors: 0** (16 шилжилтийн тест + 1 регресс + 1 checker) — регресс тест улаанаас ногоон болсон.

**«Гүн 5-д зөрчилгүй» = баталгаа мөн үү?** Үгүй. Энэ нь зөвхөн сонгосон 3 эхлэл ({0, 1, 3}), 4 event (refill зөвхөн n=2)
ба 5-аас ихгүй урттай дарааллын хүрээнд инвариант зөрчигдөхгүйг баталж байна. Урт дараалал, өөр эхний утга, өөр refill
аргумент, int-ийн overflow зэрэг хайлтын хүрээнээс гадуурх тохиолдлыг хамрахгүй; мөн бид зөвхөн дарааллын төгсгөлийн төлөвийг шалгасан.
Энэ машины төлөвийн орон зай жижиг тул итгэл өндөр боловч математик баталгаа биш.

## Дүгнэлт

Загвараас тест гаргах арга (Хэсэг B) нь FSM-ийн шилжилт бүрийг системтэйгээр хамруулж, тест бүр аль шилжилтийг шалгаж буйг
нэрээрээ тодорхой болгосон — шилжилт алга болох, guard буруу байх зэрэг алдааг сайн барина. Гэвч тест зөвхөн бидний бичсэн
assert-уудыг шалгадаг тул `hasCoin` шиг «мартагдсан» талбарын алдааг 16 ногоон тест алдсан. Инвариант шалгалт (Хэсэг C) нь
«юу гарах ёстой» гэхийн оронд «юу үргэлж үнэн байх ёстой» гэдгийг тодорхойлж, 4092 дарааллыг автоматаар хайснаар хамгийн
богино (2 алхамтай) сөрөг жишээг өгсөн. Харин checker алдаа байгааг заадаг ч засварыг тогтоон барихын тулд сөрөг жишээг
энгийн регресс тест болгох шаардлагатай байсан — хоёр арга бие биеэ нөхдөг. TLA+ (TLC) шиг багаж энэ лабын Хэсэг C-г «том»
болгодог: давхардсан төлвийг хасч төлөвийн орон зайг бүрэн хайх, гүний хязгааргүйгээр хүрч болох бүх төлвийг шалгах,
safety-ээс гадна liveness шинж чанар шалгах, олон процессын зэрэгцээ ажиллагааг загварчлах боломжтой. Ингэснээр бидний
30 орчим мөр Java-гийн «гүн 5» хязгаар нь хүрэх боломжтой төлөв бүрийг хамарсан шалгалт болж өргөжнө.

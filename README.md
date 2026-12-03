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


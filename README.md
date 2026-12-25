# Express Retail Platform (ERP)

A rapid-delivery retail management system written in Java, with a menu-driven console interface.

The application's menus and messages are in Portuguese.

## The assignment

The goal is to manage companies, clients, products, purchases and deliveries, and to notify clients about their orders. The full specification is available.

### Products

Products exist in a global catalogue, independently of the companies that sell them. Each has an ID, name, base price, category (`ALIMENTAR`, `ELECTRONICA` or `VESTUARIO`: food, electronics, clothing) and base delivery time in days.

The **recommended price** depends on the product's origin:

| Type | Recommended price |
| --- | --- |
| National, fewer than 100 units in total | 130% of base price |
| National, 100 to 10,000 units | base price |
| National, more than 10,000 units | 90% of base price |
| Imported (with origin country and customs rate `t`) | base price × (100 + t) / 100 |

"Units in total" is the sum of the stock held by all companies.

### Companies and inventory

Each company keeps its own stock and price factor per product:

`selling price = recommended price × factor`, rounded to two decimal places.

This is the only rounding in the system. An inventory change applies only if both the quantity and the factor are valid: stock can never be negative and the factor must be positive.

### Clients and baskets

Clients are identified by email, case-insensitively. Each client has one basket per company.

- A basket does not reserve stock, and its prices follow the current selling prices.
- Checkout requires at least one product and a shipping method.
- Checkout is all or nothing: if any product lacks stock, nothing changes.
- On checkout, unit prices are frozen, stock is decreased, the client is charged and the basket is reset.

### Orders and costs

A purchase is split into one or more orders:

- `UNICA`: a single order with every product.
- `PRAZO`: products with a delivery time up to the average share one order; each slower product gets its own.

Every order pays:

- the shipping fee (`NORMAL` or `EXPRESSO`, configurable fee and transit time);
- the additional services: `EMBRULHO` (gift wrap, 2 €, +1 day) and `CARTAO_OFERTA` (gift card, 1 €), which may be repeated;
- a 5 € processing fee, waived when its products are worth more than 50 €.

`delivery date = purchase date + longest product delivery time + transit time + service time`

### Time and notifications

The system date starts at day 1 and is advanced manually. Clients are notified the day before delivery (`ENTREGA_AMANHA`) and on the delivery day (`ENTREGUE`). Notifications are shown once, in the order they were sent.

### Design requirements

The code should follow the open-closed principle, so that new product types, categories, splitting strategies, shipping methods, services, notification mechanisms and search criteria can be added with minimal changes to existing code.

## Features

- Register and list companies, products and clients, and manage inventory.
- Search products by name, category or country of origin.
- Shop with per-company baskets and consult past purchases.
- Advance the date and read delivery notifications.
- Save and reload the application state (Java serialization), and import initial data from text files.

## Requirements

- JDK 22 or later (tested with JDK 25)
- `make`
- `po-uilib.jar`, the UI library provided by the course (included at the root)

## Build and run

From the repository root:

```bash
make PO_UILIB_DIR="$PWD"
java -cp po-uilib.jar:erp-core/erp-core.jar:erp-app/erp-app.jar erp.app.App
```

If `po-uilib.jar` is in `/usr/share/java` (as in the course VM), plain `make` is enough. Use `make clean` to remove build artifacts.

## Importing data

```bash
java -Dimport=data.import -cp po-uilib.jar:erp-core/erp-core.jar:erp-app/erp-app.jar erp.app.App
```

Example `data.import`:

```text
RATE:NORMAL:3:3
RATE:EXPRESSO:8:1
COMPANY:Moageira Nacional
CLIENT:Ahsoka Tano:ahsoka@jedi.org
NATIONAL:Farinha:15:ALIMENTAR:3
IMPORTED:Telemovel:200:ELECTRONICA:3:China:30
SUPPLY:1:1:150:0.9
SUPPLY:1:2:2:1.2
```

To run a test with file-based input and output:

```bash
java -Dimport=test.import -Din=test.in -Dout=test.outhyp \
     -cp po-uilib.jar:erp-core/erp-core.jar:erp-app/erp-app.jar erp.app.App
diff -b test.out test.outhyp
```

## Project structure

```text
erp-core/src/erp/        Domain model
├── Erp.java             System state and business logic
├── ErpManager.java      Persistence and import
├── basket/              Basket, splitting strategies, services
├── client/              Clients and notifications
├── company/             Companies and inventory
├── product/             Products, categories and searches
├── purchase/            Purchases, orders and shipping
└── exceptions/          File and import exceptions
erp-app/src/erp/app/     Commands and menus
```

## Design

| Concern | Approach |
| --- | --- |
| Recommended price | Polymorphism: `NationalProduct` and `ImportedProduct` implement `calculateRecommendedPrice()` |
| Order splitting | *Strategy*: `DeliveryMode`, implemented by `Unica` and `Prazo` |
| Notifications | *Strategy*: `NotificationDelivery`, with `StoredNotificationDelivery` as default |
| Searches | `Search` interface, one class per criterion |
| Layers | Domain (`erp-core`) separated from user interaction (`erp-app`) |
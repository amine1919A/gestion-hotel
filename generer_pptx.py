#!/usr/bin/env python3
"""
Génération du support de présentation PowerPoint (15 slides)
Projet : Gestion d'un hôtel - POO avancée Java
"""
from pptx import Presentation
from pptx.util import Inches, Pt, Emu
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.enum.shapes import MSO_SHAPE
from pptx.oxml.ns import qn
import copy

# =====================================================================
# PALETTE DE COULEURS (design professionnel : bleu nuit / or / teal)
# =====================================================================
NAVY      = RGBColor(0x16, 0x32, 0x4F)   # bleu nuit profond
NAVY_LT   = RGBColor(0x2A, 0x4A, 0x73)   # bleu nuit léger
GOLD      = RGBColor(0xD4, 0xAF, 0x37)   # or
TEAL      = RGBColor(0x17, 0xA2, 0xB8)   # teal accent
LIGHT     = RGBColor(0xF4, 0xF6, 0xF9)   # fond clair
WHITE     = RGBColor(0xFF, 0xFF, 0xFF)
DARK_TEXT = RGBColor(0x33, 0x33, 0x33)
GRAY      = RGBColor(0x6B, 0x72, 0x80)
GREEN     = RGBColor(0x2E, 0x7D, 0x32)
RED       = RGBColor(0xC6, 0x28, 0x28)

FONT_TITLE = "Calibri"
FONT_BODY  = "Calibri"

prs = Presentation()
prs.slide_width  = Inches(13.333)  # 16:9
prs.slide_height = Inches(7.5)

BLANK = prs.slide_layouts[6]

# =====================================================================
# OUTILS
# =====================================================================
def add_rect(slide, x, y, w, h, fill, line=None, line_w=None, shadow=False, round_=False):
    shape_type = MSO_SHAPE.ROUNDED_RECTANGLE if round_ else MSO_SHAPE.RECTANGLE
    shp = slide.shapes.add_shape(shape_type, x, y, w, h)
    shp.fill.solid()
    shp.fill.fore_color.rgb = fill
    if line is None:
        shp.line.fill.background()
    else:
        shp.line.color.rgb = line
        shp.line.width = line_w or Pt(1)
    shp.shadow.inherit = False
    return shp

def add_text(slide, x, y, w, h, runs, size=18, color=DARK_TEXT, bold=False,
             align=PP_ALIGN.LEFT, anchor=MSO_ANCHOR.TOP, line_spacing=1.0,
             space_after=4, wrap=True):
    """
    runs: liste de paragraphes. Chaque paragraphe est une liste de (texte, dict_options)
          ou simplement une chaîne de caractères.
    """
    tb = slide.shapes.add_textbox(x, y, w, h)
    tf = tb.text_frame
    tf.word_wrap = wrap
    tf.vertical_anchor = anchor
    tf.margin_left = Inches(0.05)
    tf.margin_right = Inches(0.05)
    tf.margin_top = Inches(0.02)
    tf.margin_bottom = Inches(0.02)
    first = True
    for para in runs:
        p = tf.paragraphs[0] if first else tf.add_paragraph()
        first = False
        p.alignment = align
        p.line_spacing = line_spacing
        p.space_after = Pt(space_after)
        if isinstance(para, str):
            para = [(para, {})]
        for text, opt in para:
            r = p.add_run()
            r.text = text
            r.font.size = Pt(opt.get("size", size))
            r.font.bold = opt.get("bold", bold)
            r.font.italic = opt.get("italic", False)
            r.font.color.rgb = opt.get("color", color)
            r.font.name = opt.get("font", FONT_BODY)
    return tb

def add_title(slide, text, sub=None, x=Inches(0.6), y=Inches(0.35), w=Inches(12.0)):
    # bandeau titre
    add_rect(slide, 0, 0, prs.slide_width, Inches(1.15), NAVY)
    add_rect(slide, 0, Inches(1.15), prs.slide_width, Inches(0.07), GOLD)
    add_text(slide, x, y, w - Inches(1.2), Inches(0.7),
             [[(text, {"size": 34, "bold": True, "color": WHITE})]],
             anchor=MSO_ANCHOR.MIDDLE)
    # numéro / pied de page
    add_text(slide, prs.slide_width - Inches(1.0), y, Inches(0.8), Inches(0.7),
             [[(text.split("\n")[0][-2:] if False else "", {})]], size=14, color=GOLD, align=PP_ALIGN.RIGHT)

def add_footer(slide, page_num):
    add_rect(slide, 0, prs.slide_height - Inches(0.42), prs.slide_width, Inches(0.42), LIGHT)
    add_text(slide, Inches(0.5), prs.slide_height - Inches(0.42),
             Inches(9), Inches(0.42),
             [[("Gestion d'un Hôtel  |  Mini-projet POO avancée Java  |  Groupe de 4 étudiants",
                {"size": 11, "color": GRAY})]],
             anchor=MSO_ANCHOR.MIDDLE)
    add_text(slide, prs.slide_width - Inches(1.0), prs.slide_height - Inches(0.42),
             Inches(0.6), Inches(0.42),
             [[(str(page_num), {"size": 12, "bold": True, "color": NAVY})]],
             align=PP_ALIGN.RIGHT, anchor=MSO_ANCHOR.MIDDLE)

def add_bullets(slide, x, y, w, h, items, size=16, color=DARK_TEXT, bullet_color=GOLD,
                line_spacing=1.05, space_after=8, bold_lead=False):
    """items: liste de (texte_gras_optional, reste) ou str"""
    tb = slide.shapes.add_textbox(x, y, w, h)
    tf = tb.text_frame
    tf.word_wrap = True
    first = True
    for item in items:
        p = tf.paragraphs[0] if first else tf.add_paragraph()
        first = False
        p.line_spacing = line_spacing
        p.space_after = Pt(space_after)
        # puce
        rb = p.add_run()
        rb.text = "▪  "
        rb.font.size = Pt(size)
        rb.font.color.rgb = bullet_color
        rb.font.bold = True
        rb.font.name = FONT_BODY
        if isinstance(item, str):
            item = (None, item)
        lead, rest = item
        if lead:
            rl = p.add_run()
            rl.text = lead
            rl.font.size = Pt(size)
            rl.font.bold = True
            rl.font.color.rgb = NAVY
            rl.font.name = FONT_BODY
        rr = p.add_run()
        rr.text = rest
        rr.font.size = Pt(size)
        rr.font.color.rgb = color
        rr.font.name = FONT_BODY
    return tb

def add_card(slide, x, y, w, h, title, body, accent=TEAL, title_size=15, body_size=12):
    add_rect(slide, x, y, w, h, WHITE, line=RGBColor(0xD9, 0xDE, 0xE6), line_w=Pt(1), round_=True)
    add_rect(slide, x, y, Inches(0.09), h, accent)
    add_text(slide, x + Inches(0.25), y + Inches(0.15), w - Inches(0.45), Inches(0.5),
             [[(title, {"size": title_size, "bold": True, "color": NAVY})]])
    add_text(slide, x + Inches(0.25), y + Inches(0.7), w - Inches(0.45), h - Inches(0.85),
             [[(body, {"size": body_size, "color": DARK_TEXT})]], line_spacing=1.05)

def add_notes(slide, text):
    slide.notes_slide.notes_text_frame.text = text

# =====================================================================
# SLIDE 1 — COUVERTURE
# =====================================================================
s = prs.slides.add_slide(BLANK)
add_rect(s, 0, 0, prs.slide_width, prs.slide_height, NAVY)
# bandeau or en bas
add_rect(s, 0, prs.slide_height - Inches(0.7), prs.slide_width, Inches(0.7), GOLD)
# éléments décoratifs (disques)
for i, (cx, cy, d, col) in enumerate([
    (Inches(11.0), Inches(1.2), Inches(2.6), NAVY_LT),
    (Inches(11.6), Inches(2.4), Inches(1.6), TEAL),
    (Inches(1.4), Inches(5.6), Inches(2.0), NAVY_LT),
]):
    circle = s.shapes.add_shape(MSO_SHAPE.OVAL, cx, cy, d, d)
    circle.fill.solid(); circle.fill.fore_color.rgb = col
    circle.line.fill.background(); circle.shadow.inherit = False

add_text(s, Inches(0.9), Inches(1.9), Inches(7.6), Inches(1.2),
         [[("GESTION D'UN HÔTEL", {"size": 54, "bold": True, "color": WHITE})]])
add_text(s, Inches(0.9), Inches(3.05), Inches(7.6), Inches(0.8),
         [[("Mini-projet — Programmation Orientée Objet Avancée (Java)",
            {"size": 24, "color": GOLD, "bold": True})]])
add_text(s, Inches(0.9), Inches(3.75), Inches(7.6), Inches(0.6),
         [[("Application console complète : chambres, suites, clients et réservations",
            {"size": 16, "color": RGBColor(0xCF, 0xD8, 0xE6)})]])
# séparateur
add_rect(s, Inches(0.95), Inches(4.55), Inches(2.2), Pt(2.5), GOLD)
add_text(s, Inches(0.9), Inches(4.85), Inches(7.6), Inches(1.6),
         [
             [("Réalisé par : Groupe de 4 étudiants", {"size": 16, "color": WHITE})],
             [("Module : POO avancée Java", {"size": 14, "color": RGBColor(0xCF, 0xD8, 0xE6)})],
             [("Lien GitHub : github.com/amine1919A/gestion-hotel", {"size": 14, "color": RGBColor(0xCF, 0xD8, 0xE6)})],
         ], space_after=6)
add_notes(s, "Présentez le sujet : une application Java console de gestion d'hôtel. "
             "Précisez que c'est un mini-projet en groupe de 4 étudiants pour le module POO avancée Java.")

# =====================================================================
# SLIDE 2 — SOMMAIRE
# =====================================================================
s = prs.slides.add_slide(BLANK)
add_title(s, "Sommaire")
add_bullets(s, Inches(0.9), Inches(1.7), Inches(11.5), Inches(5.0), [
    ("1. ", "Présentation générale et contexte du projet"),
    ("2. ", "Architecture objet et diagramme de classes (UML)"),
    ("3. ", "Gestion des chambres — Héritage (Chambre → Suite → SuiteFamiliale)"),
    ("4. ", "Gestion des clients — Classe abstraite et polymorphisme"),
    ("5. ", "Gestion des réservations — Règles et contraintes métier"),
    ("6. ", "Interface console — Menus et sous-menus"),
    ("7. ", "Statistiques de l'hôtel"),
    ("8. ", "Sauvegarde et chargement — Sérialisation Java"),
    ("9. ", "Notions POO avancée intégrées"),
    ("10. ", "Démonstration et conclusion"),
], size=18, space_after=14)
add_notes(s, "Présentez le plan de la présentation en 10 parties principales.")

# =====================================================================
# SLIDE 3 — PRÉSENTATION GÉNÉRALE
# =====================================================================
s = prs.slides.add_slide(BLANK)
add_title(s, "Présentation générale du projet")
add_bullets(s, Inches(0.9), Inches(1.6), Inches(6.3), Inches(5.0), [
    ("Objectif : ", "Développer une application Java de gestion d'hôtel en mode console."),
    ("Périmètre : ", "Gestion des chambres, suites, clients et réservations."),
    ("Contraintes : ", "Aucune interface graphique ; menu principal + sous-menus."),
    ("Langage : ", "Java (POO avancée)."),
    ("Mode de travail : ", "Groupes de 4 étudiants."),
], size=15, space_after=10)

add_card(s, Inches(7.6), Inches(1.7), Inches(5.0), Inches(1.5),
         "Fonctionnalités principales",
         "• Gestion des chambres / suites\n• Gestion des clients (3 types)\n• Gestion des réservations\n• Statistiques de l'hôtel\n• Sauvegarde / chargement des données", accent=TEAL)
add_card(s, Inches(7.6), Inches(3.4), Inches(5.0), Inches(1.5),
         "Règles de gestion clés",
         "• Identifiants uniques (chambre, client, réservation)\n• Chambre liée à un client existant\n• Pas de chevauchement de périodes\n• Dates cohérentes\n• Montant = durée × tarif", accent=GOLD)
add_card(s, Inches(7.6), Inches(5.1), Inches(5.0), Inches(1.5),
         "Notions POO avancée requises",
         "Héritage • Polymorphisme • Classe abstraite • Interfaces • Exceptions • Généricité • Collections • Map • Flux E/S • Sérialisation", accent=NAVY_LT)

add_notes(s, "Expliquez le cadre du projet : application console Java, gestion d'hôtel, "
             "respect des principes POO avancée, travail en groupe de 4.")

# =====================================================================
# SLIDE 4 — CONTEXTE & OBJECTIFS PÉDAGOGIQUES
# =====================================================================
s = prs.slides.add_slide(BLANK)
add_title(s, "Contexte et objectifs pédagogiques")
add_bullets(s, Inches(0.9), Inches(1.6), Inches(6.3), Inches(5.2), [
    ("Pourquoi ce projet ? ", "Mettre en pratique l'ensemble des notions du module POO avancée Java."),
    ("Conception : ", "Respect des principes de la programmation orientée objet."),
    ("Architecture : ", "Découplage entre modèle métier, gestionnaires et interface console."),
    ("Qualité : ", "Validation des saisies, gestion des exceptions, choix incorrects."),
    ("Persistance : ", "Conservation des données entre deux exécutions (fichiers)."),
], size=15, space_after=10)

# tableau des notions
add_text(s, Inches(7.6), Inches(1.6), Inches(5.0), Inches(0.5),
         [[("Notions obligatoires à intégrer", {"size": 15, "bold": True, "color": NAVY})]])
notions = [
    ("Héritage", "Chambre → Suite → SuiteFamiliale"),
    ("Polymorphisme", "toString(), revenuNet() redéfinies"),
    ("Classe abstraite", "Client (non instanciable)"),
    ("Interfaces", "ISauvegardable, IGestionnaire<T,ID>"),
    ("Exceptions", "Hiérarchie GestionException"),
    ("Généricité", "IGestionnaire paramétré"),
    ("Collections", "ArrayList, HashMap"),
    ("Map", "Index par numéro / identifiant"),
    ("Flux E/S", "ObjectOutputStream / InputStream"),
    ("Sérialisation", "Sauvegarde des objets"),
]
y = 2.2
for nom, desc in notions:
    add_rect(s, Inches(7.6), Inches(y), Inches(5.0), Inches(0.42), LIGHT, round_=True)
    add_text(s, Inches(7.75), Inches(y), Inches(1.85), Inches(0.42),
             [[(nom, {"size": 12, "bold": True, "color": NAVY})]], anchor=MSO_ANCHOR.MIDDLE)
    add_text(s, Inches(9.65), Inches(y), Inches(2.85), Inches(0.42),
             [[(desc, {"size": 11, "color": DARK_TEXT})]], anchor=MSO_ANCHOR.MIDDLE)
    y += 0.5

add_notes(s, "Présentez les objectifs pédagogiques et la liste des 10 notions POO avancée "
             "que le projet doit obligatoirement intégrer.")

# =====================================================================
# SLIDE 5 — ARCHITECTURE UML
# =====================================================================
s = prs.slides.add_slide(BLANK)
add_title(s, "Architecture objet — Diagramme de classes (aperçu)")
add_text(s, Inches(0.9), Inches(1.5), Inches(11.5), Inches(0.5),
         [[("Hiérarchie d'héritage et relations principales", {"size": 16, "bold": True, "color": NAVY})]])

# boîtes classes
classes = [
    ("Chambre", "numero, etage, categorie, nbNuits, prixNuit, fraisMenage\n+ revenuNet(), memeCategorie(), equals()", NAVY, Inches(0.9), Inches(2.1)),
    ("Suite", "+ superficie, + supplement\nrevenuNet() += supplément × nbNuits", TEAL, Inches(5.3), Inches(2.1)),
    ("SuiteFamiliale", "+ nbLits (private)\nSupplementParLit = 35\nrevenuNet() += lits × 35 × nbNuits", NAVY_LT, Inches(9.7), Inches(2.1)),
]
for nom, attrs, col, x, y in classes:
    add_rect(s, x, Inches(y), Inches(3.9), Inches(1.9), col, round_=True)
    add_text(s, x + Inches(0.15), Inches(y) + Inches(0.12), Inches(3.6), Inches(0.4),
             [[(nom, {"size": 15, "bold": True, "color": WHITE})]])
    add_text(s, x + Inches(0.15), Inches(y) + Inches(0.6), Inches(3.6), Inches(1.3),
             [[(attrs, {"size": 10.5, "color": WHITE})]], line_spacing=1.05)

# flèches d'héritage (simplifiées par texte)
add_text(s, Inches(4.75), Inches(3.15), Inches(0.6), Inches(0.4),
         [[("↑", {"size": 20, "color": GOLD})]], align=PP_ALIGN.CENTER)
add_text(s, Inches(9.15), Inches(3.15), Inches(0.6), Inches(0.4),
         [[("↑", {"size": 20, "color": GOLD})]], align=PP_ALIGN.CENTER)

# autre partie : Hotel, Client, Reservation
add_text(s, Inches(0.9), Inches(4.3), Inches(11.5), Inches(0.5),
         [[("Gestionnaires et liens", {"size": 16, "bold": True, "color": NAVY})]])
cards2 = [
    ("Hotel", "Map<Chambre> par numéro\n+ ajouterChambre, revenuTotalNet()", NAVY, Inches(0.9), Inches(4.9)),
    ("Client (abstrait)", "Standard • VIP • Entreprise\n+ getType(), getReduction()", TEAL, Inches(5.3), Inches(4.9)),
    ("Reservation", "client + chambre + dates + montant", GOLD, Inches(9.7), Inches(4.9)),
]
for nom, attrs, col, x, y in cards2:
    add_rect(s, x, Inches(y), Inches(3.9), Inches(1.7), col, round_=True)
    add_text(s, x + Inches(0.15), Inches(y) + Inches(0.1), Inches(3.6), Inches(0.4),
             [[(nom, {"size": 14, "bold": True, "color": WHITE})]])
    add_text(s, x + Inches(0.15), Inches(y) + Inches(0.55), Inches(3.6), Inches(1.1),
             [[(attrs, {"size": 10, "color": WHITE})]], line_spacing=1.05)

add_notes(s, "Présentez l'architecture objet : héritage Chambre→Suite→SuiteFamiliale, "
             "Client abstrait avec 3 sous-classes, et les gestionnaires utilisant des Map.")

# =====================================================================
# SLIDE 6 — GESTION DES CHAMBRES
# =====================================================================
s = prs.slides.add_slide(BLANK)
add_title(s, "Gestion des chambres — Héritage")
add_bullets(s, Inches(0.9), Inches(1.6), Inches(6.3), Inches(5.2), [
    ("Classe Chambre (mère) : ", "attributs protected, toString(), memeCategorie(), revenuNet(), equals() par numéro."),
    ("Classe Suite : ", "ajoute superficie et supplément de service ; redéfinit toString() et revenuNet()."),
    ("Classe SuiteFamiliale : ", "ajoute nbLits (private) et constante SupplementParLit = 35 ; redéfinit revenuNet()."),
    ("Classe Hotel : ", "Map de chambres, contrôle unicité du numéro et capacité, recherche, modification, suppression."),
], size=14.5, space_after=10)

add_card(s, Inches(7.6), Inches(1.7), Inches(5.0), Inches(1.6),
         "Revenu net (polymorphisme)",
         "Chambre : (nbNuits × prixNuit) − ménages (1 tous les 3 nuits)\nSuite : + supplément × nbNuits\nSuiteFamiliale : + nbLits × 35 × nbNuits", accent=TEAL)
add_card(s, Inches(7.6), Inches(3.6), Inches(5.0), Inches(1.6),
         "Opérations de l'hôtel",
         "Ajouter (unicité + capacité) • Afficher toutes • Rechercher par numéro • Par catégorie • Modifier • Supprimer (contrainte réservations) • Nombre de suites • Revenu total", accent=GOLD)
add_card(s, Inches(7.6), Inches(5.5), Inches(5.0), Inches(1.4),
         "Suites supérieures",
         "Retourne les suites (hors familiales) dont la superficie > celle d'une suite donnée.", accent=NAVY_LT)

add_notes(s, "Détaillez la gestion des chambres : la hiérarchie d'héritage à 3 niveaux, "
             "le polymorphisme sur revenuNet(), et les opérations de la classe Hotel.")

# =====================================================================
# SLIDE 7 — GESTION DES CLIENTS
# =====================================================================
s = prs.slides.add_slide(BLANK)
add_title(s, "Gestion des clients — Classe abstraite et polymorphisme")
add_bullets(s, Inches(0.9), Inches(1.6), Inches(6.3), Inches(5.2), [
    ("Client (abstraite) : ", "identifiant unique, nom, prénom, email, historique des réservations, getType() et getReduction() abstraits."),
    ("ClientStandard : ", "réduction 0 %."),
    ("ClientVIP : ", "réduction 10 %."),
    ("ClientEntreprise : ", "réduction 5 % + nom de l'entreprise."),
    ("Opérations : ", "ajouter, afficher, rechercher, modifier, supprimer (bloqué si réservations), consulter l'historique, détails."),
], size=14.5, space_after=10)

# cartes des 3 types
types = [
    ("Client Standard", "Réduction : 0 %", "Client classique sans avantage tarifaire.", NAVY),
    ("Client VIP", "Réduction : 10 %", "Avantage fidélité sur toutes les réservations.", TEAL),
    ("Client Entreprise", "Réduction : 5 %", "Tarif entreprise avec nom de société.", GOLD),
]
x = 0.9
for nom, redu, desc, col in types:
    add_rect(s, Inches(x), Inches(4.15), Inches(3.9), Inches(2.55), col, round_=True)
    add_text(s, Inches(x) + Inches(0.2), Inches(4.3), Inches(3.5), Inches(0.45),
             [[(nom, {"size": 16, "bold": True, "color": WHITE})]])
    add_rect(s, Inches(x) + Inches(0.2), Inches(4.85), Inches(3.5), Pt(2), RGBColor(0xFF, 0xFF, 0xFF))
    add_text(s, Inches(x) + Inches(0.2), Inches(5.0), Inches(3.5), Inches(0.5),
             [[(redu, {"size": 15, "bold": True, "color": GOLD})]])
    add_text(s, Inches(x) + Inches(0.2), Inches(5.6), Inches(3.55), Inches(1.0),
             [[(desc, {"size": 11.5, "color": WHITE})]], line_spacing=1.05)
    x += 4.15

add_notes(s, "Présentez la gestion des clients : classe abstraite Client, 3 types concrets "
             "avec polymorphisme (getType, getReduction), et les opérations CRUD.")

# =====================================================================
# SLIDE 8 — GESTION DES RÉSERVATIONS
# =====================================================================
s = prs.slides.add_slide(BLANK)
add_title(s, "Gestion des réservations — Règles et contraintes")
add_bullets(s, Inches(0.9), Inches(1.6), Inches(6.3), Inches(5.2), [
    ("Une réservation = ", "1 client existant + 1 chambre existante + dates cohérentes."),
    ("Identifiant : ", "unique pour chaque réservation."),
    ("Disponibilité : ", "une chambre ne peut avoir 2 réservations actives sur des périodes qui se chevauchent."),
    ("Montant : ", "calculé selon la durée et les tarifs de la chambre (suite + supplément, familiale + lits), moins la réduction client."),
    ("Opérations : ", "créer, rechercher, lister, par client, par chambre, modifier, annuler, détails, chambres disponibles, montant total."),
], size=14.5, space_after=10)

# schéma de chevauchement
add_rect(s, Inches(7.6), Inches(1.7), Inches(5.0), Inches(0.5), NAVY, round_=True)
add_text(s, Inches(7.6), Inches(1.7), Inches(5.0), Inches(0.5),
         [[("Contrainte de non-chevauchement", {"size": 14, "bold": True, "color": WHITE})]], align=PP_ALIGN.CENTER, anchor=MSO_ANCHOR.MIDDLE)
add_text(s, Inches(7.6), Inches(2.35), Inches(5.0), Inches(2.2),
         [
             [("Réservation existante :  [==========]", {"size": 13, "color": DARK_TEXT})],
             [("Nouvelle demande :        [====]", {"size": 13, "color": RED, "bold": True})],
             [("→ REJETÉE (chevauchement)", {"size": 12, "color": RED, "bold": True})],
             [("", {"size": 6})],
             [("Nouvelle demande :              [====]", {"size": 13, "color": GREEN, "bold": True})],
             [("→ ACCEPTÉE (hors période)", {"size": 12, "color": GREEN, "bold": True})],
         ], line_spacing=1.15, space_after=5)

add_card(s, Inches(7.6), Inches(4.9), Inches(5.0), Inches(1.9),
         "Calcul du montant",
         "Montant = (nuits × prixNuit) + suppléments (suite/familiale) × (1 − réduction client / 100).\nExemple VIP : 10 % de réduction appliquée.", accent=TEAL)

add_notes(s, "Expliquez les règles de gestion des réservations : unicité, client et chambre existants, "
             "pas de chevauchement, cohérence des dates, calcul du montant avec réduction client.")

# =====================================================================
# SLIDE 9 — INTERFACE CONSOLE
# =====================================================================
s = prs.slides.add_slide(BLANK)
add_title(s, "Interface console — Menus et sous-menus")
add_bullets(s, Inches(0.9), Inches(1.6), Inches(6.3), Inches(5.2), [
    ("Menu principal : ", "6 rubriques (chambres, clients, réservations, statistiques, sauvegarde, quitter)."),
    ("Sous-menus : ", "une rubrique par domaine avec l'ensemble des fonctionnalités."),
    ("Saisie : ", "choix au clavier, validation des entrées, gestion des choix incorrects."),
    ("Retour : ", "possibilité de revenir au menu précédent à tout moment."),
], size=15, space_after=10)

# mockup console (texte stylisé)
add_rect(s, Inches(7.6), Inches(1.7), Inches(5.0), Inches(4.9), RGBColor(0x0D, 0x11, 0x17), round_=True)
lines = [
    ("==========================================", RGBColor(0x55, 0x66, 0x77)),
    ("      GESTION D'UN HÔTEL - MENU PRINCIPAL", WHITE),
    ("==========================================", RGBColor(0x55, 0x66, 0x77)),
    ("1. Gestion des chambres", GOLD),
    ("2. Gestion des clients", TEAL),
    ("3. Gestion des réservations", NAVY_LT),
    ("4. Statistiques de l'hôtel", RGBColor(0x8E, 0x44, 0xAD)),
    ("5. Sauvegarde / chargement", GREEN),
    ("6. Quitter l'application", RED),
    ("------------------------------------------", RGBColor(0x55, 0x66, 0x77)),
    ("Votre choix : _", RGBColor(0x00, 0xFF, 0x00)),
]
ly = 1.95
for txt, col in lines:
    add_text(s, Inches(7.85), Inches(ly), Inches(4.6), Inches(0.35),
             [[(txt, {"size": 12.5, "color": col, "font": "Consolas"})]])
    ly += 0.43

add_notes(s, "Montrez l'interface console : menu principal, sous-menus, saisie clavier, "
             "validation et gestion des erreurs.")

# =====================================================================
# SLIDE 10 — STATISTIQUES
# =====================================================================
s = prs.slides.add_slide(BLANK)
add_title(s, "Consultation des statistiques de l'hôtel")
stats = [
    ("Nombre total de chambres", "1 / capacité 100", "Chambres présentes dans l'hôtel"),
    ("Suites et suites familiales", "Suites : X | Familiales : Y", "Répartition par type de chambre"),
    ("Revenu net total", "XXX.XX €", "Somme des revenus nets de toutes les chambres"),
    ("Clients enregistrés", "X clients", "Nombre de clients dans la base"),
    ("Réservations totales", "X réservations", "Toutes les réservations enregistrées"),
    ("Taux d'occupation", "XX %", "Chambres avec réservation active"),
]
y = 1.7
for i, (titre, val, desc) in enumerate(stats):
    col = NAVY if i % 2 == 0 else NAVY_LT
    add_rect(s, Inches(0.9), Inches(y), Inches(11.5), Inches(0.72), WHITE, line=RGBColor(0xD9,0xDE,0xE6), line_w=Pt(1), round_=True)
    add_rect(s, Inches(0.9), Inches(y), Inches(0.09), Inches(0.72), GOLD)
    add_text(s, Inches(1.15), Inches(y), Inches(4.2), Inches(0.72),
             [[(titre, {"size": 13.5, "bold": True, "color": NAVY})]], anchor=MSO_ANCHOR.MIDDLE)
    add_text(s, Inches(5.5), Inches(y), Inches(2.6), Inches(0.72),
             [[(val, {"size": 14, "bold": True, "color": TEAL})]], anchor=MSO_ANCHOR.MIDDLE, align=PP_ALIGN.RIGHT)
    add_text(s, Inches(8.25), Inches(y), Inches(4.0), Inches(0.72),
             [[(desc, {"size": 11.5, "color": GRAY})]], anchor=MSO_ANCHOR.MIDDLE)
    y += 0.82

add_notes(s, "Présentez les statistiques disponibles : nombre de chambres, suites, revenu net, "
             "clients, réservations et taux d'occupation.")

# =====================================================================
# SLIDE 11 — SAUVEGARDE / CHARGEMENT
# =====================================================================
s = prs.slides.add_slide(BLANK)
add_title(s, "Sauvegarde et chargement — Sérialisation Java")
add_bullets(s, Inches(0.9), Inches(1.6), Inches(6.3), Inches(5.2), [
    ("Objectif : ", "Conserver les données entre deux exécutions de l'application."),
    ("Données sauvegardées : ", "chambres, clients et réservations (état complet)."),
    ("Mécanisme : ", "sérialisation/désérialisation Java (ObjectOutputStream / ObjectInputStream)."),
    ("Fichier : ", "data/sauvegarde.ser (conteneur unique Sauvegarde)."),
    ("Intégration : ", "options dans le menu principal (sauvegarder / charger)."),
], size=15, space_after=10)

# schéma flux
add_rect(s, Inches(7.6), Inches(1.8), Inches(5.0), Inches(0.5), NAVY, round_=True)
add_text(s, Inches(7.6), Inches(1.8), Inches(5.0), Inches(0.5),
         [[("Flux de persistance", {"size": 14, "bold": True, "color": WHITE})]], align=PP_ALIGN.CENTER, anchor=MSO_ANCHOR.MIDDLE)
flux = [
    ("Application (objets en mémoire)", NAVY_LT),
    ("↓ ObjectOutputStream", GOLD),
    ("Fichier sauvegarde.ser (disque)", TEAL),
    ("↑ ObjectInputStream", GOLD),
    ("Chargement → objets restaurés", NAVY_LT),
]
fy = 2.5
for txt, col in flux:
    add_rect(s, Inches(7.6), Inches(fy), Inches(5.0), Inches(0.62), WHITE, line=col, line_w=Pt(1.5), round_=True)
    add_text(s, Inches(7.6), Inches(fy), Inches(5.0), Inches(0.62),
             [[(txt, {"size": 12, "bold": True, "color": col if col != WHITE else NAVY})]],
             align=PP_ALIGN.CENTER, anchor=MSO_ANCHOR.MIDDLE)
    fy += 0.72

add_notes(s, "Expliquez la sauvegarde par sérialisation Java : conteneur Sauvegarde, "
             "flux ObjectOutputStream/ObjectInputStream, fichier .ser.")

# =====================================================================
# SLIDE 12 — NOTIONS POO INTÉGRÉES
# =====================================================================
s = prs.slides.add_slide(BLANK)
add_title(s, "Notions POO avancée intégrées — Justification")
notions_table = [
    ("Héritage", "Chambre → Suite → SuiteFamiliale", "Réutilisation du code, spécialisation des suites.", NAVY),
    ("Polymorphisme", "toString(), revenuNet() redéfinis", "Un appel unique traite Chambre, Suite, SuiteFamiliale.", TEAL),
    ("Classe abstraite", "Client non instanciable", "Force la définition des types concrets (Standard, VIP, Entreprise).", GOLD),
    ("Interfaces", "ISauvegardable, IGestionnaire<T,ID>", "Contrats pour la persistance et les opérations CRUD génériques.", NAVY_LT),
    ("Exceptions", "Hiérarchie GestionException (9 types)", "Gestion fine des erreurs métier (chambre inconnue, conflit, capacité…).", RED),
    ("Généricité", "IGestionnaire paramétré", "Une interface type pour chambres, clients et réservations.", TEAL),
    ("Collections / Map", "ArrayList, HashMap", "Stockage efficace et accès rapide par clé (numéro, identifiant, ID).", NAVY),
    ("Flux E/S + Sérialisation", "ObjectOutput/InputStream", "Persistance des données sur disque entre exécutions.", GOLD),
]
y = 1.6
for nom, impl, justif, col in notions_table:
    add_rect(s, Inches(0.9), Inches(y), Inches(11.5), Inches(0.62), WHITE, line=RGBColor(0xD9,0xDE,0xE6), line_w=Pt(1), round_=True)
    add_rect(s, Inches(0.9), Inches(y), Inches(0.09), Inches(0.62), col)
    add_text(s, Inches(1.15), Inches(y), Inches(2.5), Inches(0.62),
             [[(nom, {"size": 13, "bold": True, "color": col})]], anchor=MSO_ANCHOR.MIDDLE)
    add_text(s, Inches(3.75), Inches(y), Inches(3.6), Inches(0.62),
             [[(impl, {"size": 11.5, "color": DARK_TEXT, "italic": True})]], anchor=MSO_ANCHOR.MIDDLE)
    add_text(s, Inches(7.45), Inches(y), Inches(4.9), Inches(0.62),
             [[(justif, {"size": 11.5, "color": GRAY})]], anchor=MSO_ANCHOR.MIDDLE)
    y += 0.72

add_notes(s, "Justifiez chaque choix de conception par rapport aux besoins fonctionnels et à l'architecture.")

# =====================================================================
# SLIDE 13 — TECHNOLOGIES & OUTILS
# =====================================================================
s = prs.slides.add_slide(BLANK)
add_title(s, "Technologies et outils utilisés")
tech = [
    ("Langage", "Java (JDK)", "Programmation orientée objet avancée.", NAVY),
    "séparateur",
    ("Paradigme", "POO avancée", "Héritage, polymorphisme, abstraction, interfaces.", TEAL),
    "séparateur",
    ("Structures de données", "Collections & Map", "ArrayList, HashMap pour le stockage et l'indexation.", GOLD),
    "séparateur",
    ("Gestion d'erreurs", "Exceptions", "Hiérarchie GestionException pour les erreurs métier.", NAVY_LT),
    "séparateur",
    ("Persistance", "Sérialisation Java", "ObjectOutputStream / ObjectInputStream (fichier .ser).", TEAL),
    "séparateur",
    ("Interface", "Console (Scanner)", "Menus interactifs, validation des saisies.", NAVY),
    "séparateur",
    ("Versionning", "Git + GitHub", "Dépôt : github.com/amine1919A/gestion-hotel.", GREEN),
]
y = 1.7
for item in tech:
    if item == "séparateur":
        add_rect(s, Inches(0.9), Inches(y) + Inches(0.28), Inches(11.5), Pt(1), RGBColor(0xE9, 0xEC, 0xF0))
        y += 0.62
        continue
    nom, val, desc, col = item
    add_rect(s, Inches(0.9), Inches(y), Inches(11.5), Inches(0.66), WHITE, line=RGBColor(0xD9,0xDE,0xE6), line_w=Pt(1), round_=True)
    add_rect(s, Inches(0.9), Inches(y), Inches(0.09), Inches(0.66), col)
    add_text(s, Inches(1.15), Inches(y), Inches(2.4), Inches(0.66),
             [[(nom, {"size": 13, "bold": True, "color": col})]], anchor=MSO_ANCHOR.MIDDLE)
    add_text(s, Inches(3.65), Inches(y), Inches(3.0), Inches(0.66),
             [[(val, {"size": 13, "bold": True, "color": NAVY})]], anchor=MSO_ANCHOR.MIDDLE)
    add_text(s, Inches(6.75), Inches(y), Inches(5.6), Inches(0.66),
             [[(desc, {"size": 11.5, "color": GRAY})]], anchor=MSO_ANCHOR.MIDDLE)
    y += 0.76

add_notes(s, "Listez les technologies : Java, POO avancée, Collections/Map, Exceptions, "
             "Sérialisation, Console, Git/GitHub.")

# =====================================================================
# SLIDE 14 — DÉMONSTRATION
# =====================================================================
s = prs.slides.add_slide(BLANK)
add_title(s, "Démonstration — Déroulement proposé")
etapes = [
    ("1", "Lancer l'application", "java -cp bin Main", "Le menu principal s'affiche."),
    ("2", "Gestion des chambres", "Ajouter une chambre / suite / suite familiale", "Vérification unicité + capacité."),
    ("3", "Gestion des clients", "Ajouter un client VIP / Entreprise", "Identifiant unique, réduction appliquée."),
    ("4", "Gestion des réservations", "Créer une réservation", "Contrôle de disponibilité, calcul du montant."),
    ("5", "Statistiques", "Consulter le revenu net et l'occupation", "Indicateurs clés de l'hôtel."),
    ("6", "Sauvegarde / Chargement", "Sauvegarder puis relancer l'application", "Données restaurées via sérialisation."),
]
y = 1.7
for num, titre, action, res in etapes:
    add_rect(s, Inches(0.9), Inches(y), Inches(0.55), Inches(0.55), NAVY, round_=True)
    add_text(s, Inches(0.9), Inches(y), Inches(0.55), Inches(0.55),
             [[(num, {"size": 16, "bold": True, "color": WHITE})]], align=PP_ALIGN.CENTER, anchor=MSO_ANCHOR.MIDDLE)
    add_text(s, Inches(1.65), Inches(y), Inches(3.2), Inches(0.66),
             [[(titre, {"size": 14, "bold": True, "color": NAVY})]], anchor=MSO_ANCHOR.MIDDLE)
    add_text(s, Inches(4.95), Inches(y), Inches(3.4), Inches(0.66),
             [[(action, {"size": 11.5, "color": DARK_TEXT, "italic": True})]], anchor=MSO_ANCHOR.MIDDLE)
    add_text(s, Inches(8.45), Inches(y), Inches(3.9), Inches(0.66),
             [[(res, {"size": 11.5, "color": GRAY})]], anchor=MSO_ANCHOR.MIDDLE)
    y += 0.82

add_notes(s, "Présentez la démonstration étape par étape de l'application.")

# =====================================================================
# SLIDE 15 — CONCLUSION
# =====================================================================
s = prs.slides.add_slide(BLANK)
add_rect(s, 0, 0, prs.slide_width, prs.slide_height, NAVY)
add_rect(s, 0, prs.slide_height - Inches(0.7), prs.slide_width, Inches(0.7), GOLD)
add_text(s, Inches(0.9), Inches(1.5), Inches(11.5), Inches(1.0),
         [[("Conclusion et remerciements", {"size": 36, "bold": True, "color": WHITE})]])
add_bullets(s, Inches(0.9), Inches(2.8), Inches(11.5), Inches(3.0), [
    ("✔ ", "Application complète de gestion d'hôtel en console (chambres, clients, réservations)."),
    ("✔ ", "Respect de l'ensemble des notions POO avancée requises (héritage, polymorphisme, abstraite, interfaces, exceptions, généricité, collections, Map, flux E/S, sérialisation)."),
    ("✔ ", "Persistance des données par sérialisation Java."),
    ("✔ ", "Code structuré, commenté et versionné sur GitHub."),
], size=17, bullet_color=GOLD, space_after=12)
add_text(s, Inches(0.9), Inches(5.9), Inches(11.5), Inches(1.0),
         [[("Merci pour votre attention !  |  github.com/amine1919A/gestion-hotel",
            {"size": 18, "bold": True, "color": GOLD})]])
add_notes(s, "Concluez en résumant les points forts et remerciez le jury/auditoire.")

prs.save("/home/amine/projet-hotel/presentation_gestion_hotel.pptx")
print("Présentation générée : presentation_gestion_hotel.pptx")
print("Nombre de slides :", len(prs.slides.__iter__.__self__._sldIdLst))

package com.example.game

object Localization {

    fun cardGloss(card: TarocchinoCard, lang: GameLanguage): String {
        if (card.suit == Suit.TRIONFI) {
            return when (card.trionfoKind) {
                TrionfoKind.ANGELO -> when (lang) {
                    GameLanguage.EN -> "Angel / Judgment"
                    GameLanguage.FR -> "l'Ange / le Jugement"
                    GameLanguage.IT -> "Angelo / Giudizio"
                }
                TrionfoKind.MONDO -> when (lang) {
                    GameLanguage.EN -> "World"
                    GameLanguage.FR -> "le Monde"
                    GameLanguage.IT -> "il Mondo"
                }
                TrionfoKind.SOLE -> when (lang) {
                    GameLanguage.EN -> "Sun"
                    GameLanguage.FR -> "le Soleil"
                    GameLanguage.IT -> "il Sole"
                }
                TrionfoKind.LUNA -> when (lang) {
                    GameLanguage.EN -> "Moon"
                    GameLanguage.FR -> "la Lune"
                    GameLanguage.IT -> "la Luna"
                }
                TrionfoKind.STELLA -> when (lang) {
                    GameLanguage.EN -> "Star (16)"
                    GameLanguage.FR -> "l'Étoile (16)"
                    GameLanguage.IT -> "la Stella (16)"
                }
                TrionfoKind.SAETTA -> when (lang) {
                    GameLanguage.EN -> "Tower / Thunderbolt (15)"
                    GameLanguage.FR -> "la Maison Dieu / la Foudre (15)"
                    GameLanguage.IT -> "Torre / Saetta (15)"
                }
                TrionfoKind.DIAVOLO -> when (lang) {
                    GameLanguage.EN -> "Devil (14)"
                    GameLanguage.FR -> "le Diable (14)"
                    GameLanguage.IT -> "il Diavolo (14)"
                }
                TrionfoKind.MORTE -> when (lang) {
                    GameLanguage.EN -> "Death (13)"
                    GameLanguage.FR -> "la Mort (13)"
                    GameLanguage.IT -> "la Morte (13)"
                }
                TrionfoKind.TRADITORE -> when (lang) {
                    GameLanguage.EN -> "Hanged Man / Traitor (12)"
                    GameLanguage.FR -> "le Pendu / le Traître (12)"
                    GameLanguage.IT -> "Appeso / Traditore (12)"
                }
                TrionfoKind.VECCHIO -> when (lang) {
                    GameLanguage.EN -> "Hermit / Old Man (11)"
                    GameLanguage.FR -> "l'Ermite / le Vieillard (11)"
                    GameLanguage.IT -> "Eremita / Vecchio (11)"
                }
                TrionfoKind.RUOTA -> when (lang) {
                    GameLanguage.EN -> "Wheel of Fortune (10)"
                    GameLanguage.FR -> "la Roue de Fortune (10)"
                    GameLanguage.IT -> "Ruota della Fortuna (10)"
                }
                TrionfoKind.FORTEZZA -> when (lang) {
                    GameLanguage.EN -> "Fortitude / Strength (9)"
                    GameLanguage.FR -> "la Force (9)"
                    GameLanguage.IT -> "la Fortezza (9)"
                }
                TrionfoKind.GIUSTIZIA -> when (lang) {
                    GameLanguage.EN -> "Justice (8)"
                    GameLanguage.FR -> "la Justice (8)"
                    GameLanguage.IT -> "la Giustizia (8)"
                }
                TrionfoKind.TEMPERANZA -> when (lang) {
                    GameLanguage.EN -> "Temperance (7)"
                    GameLanguage.FR -> "Tempérance (7)"
                    GameLanguage.IT -> "la Temperanza (7)"
                }
                TrionfoKind.CARRO -> when (lang) {
                    GameLanguage.EN -> "Chariot (6)"
                    GameLanguage.FR -> "le Chariot (6)"
                    GameLanguage.IT -> "il Carro (6)"
                }
                TrionfoKind.AMORE -> when (lang) {
                    GameLanguage.EN -> "Love / Lovers (5)"
                    GameLanguage.FR -> "l'Amour / l'Amoureux (5)"
                    GameLanguage.IT -> "l'Amore (5)"
                }
                TrionfoKind.MORO_1, TrionfoKind.MORO_2, TrionfoKind.MORO_3, TrionfoKind.MORO_4 -> when (lang) {
                    GameLanguage.EN -> "Moor (equal rank; last wins)"
                    GameLanguage.FR -> "Maure (rang égal ; dernier gagne)"
                    GameLanguage.IT -> "Moro (pari grado; vince l'ultimo)"
                }
                TrionfoKind.BEGATO -> when (lang) {
                    GameLanguage.EN -> "Bégato / Magician (lowest; wildcard)"
                    GameLanguage.FR -> "le Bateleur (le plus bas ; joker)"
                    GameLanguage.IT -> "Bégato (il più basso; contatore)"
                }
                TrionfoKind.MATTO -> when (lang) {
                    GameLanguage.EN -> "Fool (owner keeps it, owes 1 card)"
                    GameLanguage.FR -> "le Mat (gardé, doit 1 carte)"
                    GameLanguage.IT -> "Matto (resta tuo, devi 1 cartaccia)"
                }
                null -> card.traditionalName
            }
        }
        val suitLabel = suitName(card.suit, lang)
        val rankLabel = when (card.courtRank) {
            CourtRank.RE -> when (lang) {
                GameLanguage.EN -> "King"
                GameLanguage.FR -> "Roi"
                GameLanguage.IT -> "Re"
            }
            CourtRank.REGINA -> when (lang) {
                GameLanguage.EN -> "Queen"
                GameLanguage.FR -> "Dame"
                GameLanguage.IT -> "Regina"
            }
            CourtRank.CAVALLO -> when (lang) {
                GameLanguage.EN -> "Cavalier"
                GameLanguage.FR -> "Cavalier"
                GameLanguage.IT -> "Cavallo"
            }
            CourtRank.FANTE -> when (lang) {
                GameLanguage.EN -> "Jack"
                GameLanguage.FR -> "Valet"
                GameLanguage.IT -> "Fante"
            }
            CourtRank.ASSO -> when (lang) {
                GameLanguage.EN -> if (card.suit.isRed) "Ace (high pip)" else "Ace (low pip)"
                GameLanguage.FR -> if (card.suit.isRed) "As (haut)" else "As (bas)"
                GameLanguage.IT -> if (card.suit.isRed) "Asso (alto)" else "Asso (basso)"
            }
            CourtRank.NUM -> card.suitPip?.toString() ?: ""
            null -> ""
        }
        return "$rankLabel — $suitLabel"
    }

    fun cardPairValueLabel(card: TarocchinoCard, lang: GameLanguage): String = if (card.isSpecialHonor) {
        when (lang) {
            GameLanguage.EN -> "${card.honorValue} points (paired)"
            GameLanguage.FR -> "${card.honorValue} points (en paire)"
            GameLanguage.IT -> "${card.honorValue} punti (con cartaccia)"
        }
    } else {
        when (lang) {
            GameLanguage.EN -> "Cartaccia (2 = 1 point)"
            GameLanguage.FR -> "Cartaccia (2 = 1 point)"
            GameLanguage.IT -> "Cartaccia (2 = 1 punto)"
        }
    }

    fun cardStyleLabel(style: CardStyle, lang: GameLanguage): String = when (style) {
        CardStyle.BOLOGNESE_MAMLUK -> when (lang) {
            GameLanguage.EN -> "Bolognese"
            GameLanguage.FR -> "Bolognais"
            GameLanguage.IT -> "Bolognesi"
        }
        CardStyle.FRENCH_PLUS -> when (lang) {
            GameLanguage.EN -> "French+"
            GameLanguage.FR -> "Français+"
            GameLanguage.IT -> "Francesi+"
        }
    }

    fun toolbarSuitsLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Suits"
        GameLanguage.FR -> "Enseignes"
        GameLanguage.IT -> "Semi"
    }

    fun trickProgressLabel(trick: Int, lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Trick $trick of 15"
        GameLanguage.FR -> "Levée $trick sur 15"
        GameLanguage.IT -> "Presa $trick di 15"
    }

    fun cardsCountPlaque(count: Int, lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "$count cards"
        GameLanguage.FR -> "$count cartes"
        GameLanguage.IT -> "$count carte"
    }

    fun pointsPlaque(pts: Int, lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "$pts points"
        GameLanguage.FR -> "$pts points"
        GameLanguage.IT -> "$pts punti"
    }

    fun toolbarRulesShort(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Rules"
        GameLanguage.FR -> "Règles"
        GameLanguage.IT -> "Regole"
    }

    fun toolbarMoreShort(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "More"
        GameLanguage.FR -> "Plus"
        GameLanguage.IT -> "Altro"
    }

    fun toolbarAudioShort(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Audio"
        GameLanguage.FR -> "Audio"
        GameLanguage.IT -> "Audio"
    }

    fun toolbarLanguageShort(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Language"
        GameLanguage.FR -> "Langue"
        GameLanguage.IT -> "Lingua"
    }

    fun onOffLabel(enabled: Boolean, lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> if (enabled) "ON" else "OFF"
        GameLanguage.FR -> if (enabled) "ON" else "OFF"
        GameLanguage.IT -> if (enabled) "ON" else "OFF"
    }

    fun suitName(suit: Suit, lang: GameLanguage): String = when (suit) {
        Suit.DENARI -> when (lang) {
            GameLanguage.EN -> "Coins"
            GameLanguage.FR -> "Deniers"
            GameLanguage.IT -> "Denari"
        }
        Suit.COPPE -> when (lang) {
            GameLanguage.EN -> "Cups"
            GameLanguage.FR -> "Coupes"
            GameLanguage.IT -> "Coppe"
        }
        Suit.SPADE -> when (lang) {
            GameLanguage.EN -> "Swords"
            GameLanguage.FR -> "Épées"
            GameLanguage.IT -> "Spade"
        }
        Suit.BASTONI -> when (lang) {
            GameLanguage.EN -> "Batons"
            GameLanguage.FR -> "Bâtons"
            GameLanguage.IT -> "Bastoni"
        }
        Suit.TRIONFI -> when (lang) {
            GameLanguage.EN -> "Trumps"
            GameLanguage.FR -> "Atouts"
            GameLanguage.IT -> "Trionfi"
        }
    }

    fun teamLabel(team: Team, lang: GameLanguage): String = when (team) {
        Team.NOI -> when (lang) {
            GameLanguage.EN -> "Us"
            GameLanguage.FR -> "Nous"
            GameLanguage.IT -> "Noi"
        }
        Team.LORO -> when (lang) {
            GameLanguage.EN -> "Them"
            GameLanguage.FR -> "Eux"
            GameLanguage.IT -> "Loro"
        }
    }

    fun seatName(seat: PlayerSeat, lang: GameLanguage): String = when (seat) {
        PlayerSeat.SOUTH -> when (lang) {
            GameLanguage.EN -> "You"
            GameLanguage.FR -> "Vous"
            GameLanguage.IT -> "Tu"
        }
        PlayerSeat.NORTH -> when (lang) {
            GameLanguage.EN -> "Partner"
            GameLanguage.FR -> "Partenaire"
            GameLanguage.IT -> "Socio"
        }
        PlayerSeat.EAST -> when (lang) {
            GameLanguage.EN -> "East"
            GameLanguage.FR -> "Est"
            GameLanguage.IT -> "Est"
        }
        PlayerSeat.WEST -> when (lang) {
            GameLanguage.EN -> "West"
            GameLanguage.FR -> "Ouest"
            GameLanguage.IT -> "Ovest"
        }
    }

    fun dealBadge(deal: Int, lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Deal $deal / 4"
        GameLanguage.FR -> "Donne $deal / 4"
        GameLanguage.IT -> "Smazzata $deal / 4"
    }

    fun dealBadgeForMode(deal: Int, mode: GameMode, lang: GameLanguage): String = when (mode) {
        GameMode.QUATTRO_SCARTATE -> dealBadge(deal, lang)
        GameMode.OTTOCENTO -> when (lang) {
            GameLanguage.EN -> "Deal $deal • to 800"
            GameLanguage.FR -> "Donne $deal • à 800"
            GameLanguage.IT -> "Smazzata $deal • agli 800"
        }
    }

    fun modeName(mode: GameMode, lang: GameLanguage): String = when (mode) {
        GameMode.QUATTRO_SCARTATE -> when (lang) {
            GameLanguage.EN -> "Quattro Scartate"
            GameLanguage.FR -> "Quatre Scartate"
            GameLanguage.IT -> "Quattro Scartate"
        }
        GameMode.OTTOCENTO -> "Ottocento"
    }

    fun modeSubtitle(mode: GameMode, lang: GameLanguage): String = when (mode) {
        GameMode.QUATTRO_SCARTATE -> when (lang) {
            GameLanguage.EN -> "4 deals (one per dealer) • highest total wins"
            GameLanguage.FR -> "4 donnes (une par donneur) • meilleur total"
            GameLanguage.IT -> "4 smazzate • vince chi fa più punti"
        }
        GameMode.OTTOCENTO -> when (lang) {
            GameLanguage.EN -> "First team to 800 points"
            GameLanguage.FR -> "Première équipe à 800 points"
            GameLanguage.IT -> "Vince chi arriva per primo a 800"
        }
    }

    fun chooseModePrompt(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Choose your table"
        GameLanguage.FR -> "Choisissez votre table"
        GameLanguage.IT -> "Scegli la modalità"
    }

    fun playBtn(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Play"
        GameLanguage.FR -> "Jouer"
        GameLanguage.IT -> "Gioca"
    }

    fun homeLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Modes"
        GameLanguage.FR -> "Modes"
        GameLanguage.IT -> "Modalità"
    }

    fun newMatchForModeBtn(mode: GameMode, lang: GameLanguage): String = when (mode) {
        GameMode.QUATTRO_SCARTATE -> newMatchBtn(lang)
        GameMode.OTTOCENTO -> when (lang) {
            GameLanguage.EN -> "New Ottocento (to 800)"
            GameLanguage.FR -> "Nouvel Ottocento (à 800)"
            GameLanguage.IT -> "Nuovo Ottocento (agli 800)"
        }
    }

    fun difficultyLabel(diff: BotDifficulty, lang: GameLanguage): String = when (diff) {
        BotDifficulty.EASY -> when (lang) {
            GameLanguage.EN -> "Easy"
            GameLanguage.FR -> "Facile"
            GameLanguage.IT -> "Facile"
        }
        BotDifficulty.MEDIUM -> when (lang) {
            GameLanguage.EN -> "Medium"
            GameLanguage.FR -> "Moyen"
            GameLanguage.IT -> "Medio"
        }
        BotDifficulty.HARD -> when (lang) {
            GameLanguage.EN -> "Hard"
            GameLanguage.FR -> "Difficile"
            GameLanguage.IT -> "Difficile"
        }
        BotDifficulty.MIXED -> when (lang) {
            GameLanguage.EN -> "Mixed"
            GameLanguage.FR -> "Mixte"
            GameLanguage.IT -> "Misto"
        }
    }

    fun botLevelHeader(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Bot level"
        GameLanguage.FR -> "Niveau des bots"
        GameLanguage.IT -> "Livello bot"
    }

    fun autoMoveBtn(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Auto move"
        GameLanguage.FR -> "Coup auto"
        GameLanguage.IT -> "Mossa auto"
    }

    fun easterEggTitle(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Table Peek — Hands & Bots"
        GameLanguage.FR -> "Aperçu — Mains & Bots"
        GameLanguage.IT -> "Occhio al tavolo — Carte e Bot"
    }

    fun easterEggHintNote(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Switch between Bolognese and French+ cards anytime from the top bar."
        GameLanguage.FR -> "Changez entre cartes Bolognaises et Français+ depuis la barre du haut."
        GameLanguage.IT -> "Cambia tra carte Bolognesi e Francesi+ in qualsiasi momento dalla barra in alto."
    }

    fun humanLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Human"
        GameLanguage.FR -> "Humain"
        GameLanguage.IT -> "Umano"
    }

    fun difficultyShortHint(diff: BotDifficulty, lang: GameLanguage): String = when (diff) {
        BotDifficulty.EASY -> when (lang) {
            GameLanguage.EN -> "Casual"
            GameLanguage.FR -> "Détente"
            GameLanguage.IT -> "Semplice"
        }
        BotDifficulty.MEDIUM -> when (lang) {
            GameLanguage.EN -> "Counting"
            GameLanguage.FR -> "Comptage"
            GameLanguage.IT -> "Tattico"
        }
        BotDifficulty.HARD -> when (lang) {
            GameLanguage.EN -> "Expert"
            GameLanguage.FR -> "Stratège"
            GameLanguage.IT -> "Esperto"
        }
        BotDifficulty.MIXED -> when (lang) {
            GameLanguage.EN -> "Table mix"
            GameLanguage.FR -> "Mélange"
            GameLanguage.IT -> "Mix tavolo"
        }
    }

    fun tablePaceHeader(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Table Pace"
        GameLanguage.FR -> "Rythme"
        GameLanguage.IT -> "Ritmo"
    }

    fun speedLabel(speed: GameSpeed, lang: GameLanguage): String = when (speed) {
        GameSpeed.CALM -> when (lang) {
            GameLanguage.EN -> "Calm"
            GameLanguage.FR -> "Calme"
            GameLanguage.IT -> "Calmo"
        }
        GameSpeed.NORMAL -> when (lang) {
            GameLanguage.EN -> "Normal"
            GameLanguage.FR -> "Normal"
            GameLanguage.IT -> "Normale"
        }
        GameSpeed.FAST -> when (lang) {
            GameLanguage.EN -> "Fast"
            GameLanguage.FR -> "Rapide"
            GameLanguage.IT -> "Veloce"
        }
    }

    fun skipLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Skip"
        GameLanguage.FR -> "Passer"
        GameLanguage.IT -> "Salta"
    }

    fun exitAppLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Exit app"
        GameLanguage.FR -> "Quitter"
        GameLanguage.IT -> "Chiudi app"
    }

    fun exitConfirmTitle(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Close Carte Lunghe?"
        GameLanguage.FR -> "Quitter Carte Lunghe ?"
        GameLanguage.IT -> "Chiudere Carte Lunghe?"
    }

    fun exitConfirmBody(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Return to the device home screen."
        GameLanguage.FR -> "Revenir à l'écran d'accueil."
        GameLanguage.IT -> "Tornare alla schermata home del dispositivo."
    }

    fun cancelLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Cancel"
        GameLanguage.FR -> "Annuler"
        GameLanguage.IT -> "Annulla"
    }

    fun cutDeckPrompt(cutter: PlayerSeat, isHuman: Boolean, lang: GameLanguage): String =
        if (isHuman) when (lang) {
            GameLanguage.EN -> "Cut the deck"
            GameLanguage.FR -> "Coupez le jeu"
            GameLanguage.IT -> "Taglia il mazzo"
        } else when (lang) {
            GameLanguage.EN -> "${seatName(cutter, lang)} is cutting the deck..."
            GameLanguage.FR -> "${seatName(cutter, lang)} coupe le jeu..."
            GameLanguage.IT -> "${seatName(cutter, lang)} taglia il mazzo..."
        }

    fun cutDeckBtn(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Cut here"
        GameLanguage.FR -> "Couper ici"
        GameLanguage.IT -> "Taglia qui"
    }

    fun dealingPrompt(count: Int, lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Dealing cards... ($count/62)"
        GameLanguage.FR -> "Distribution... ($count/62)"
        GameLanguage.IT -> "Distribuzione carte... ($count/62)"
    }

    fun lastTrickLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Last Trick"
        GameLanguage.FR -> "Dernière levée"
        GameLanguage.IT -> "Ultima presa"
    }

    fun discardPrompt(remaining: Int, lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Scartata: choose $remaining card(s) for the monte (no Kings or 4 Tarocchi)"
        GameLanguage.FR -> "Scartata : écartez $remaining carte(s) (hors Rois et 4 Tarocchi)"
        GameLanguage.IT -> "Scartata: scegli $remaining cart${if (remaining == 1) "a" else "e"} per il monte (niente Re o 4 Tarocchi)"
    }

    fun confirmDiscardBtn(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Discard 2"
        GameLanguage.FR -> "Écarter 2"
        GameLanguage.IT -> "Scarta 2"
    }

    fun declarePrompt(pts: Int, lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Hand combinations: +$pts points"
        GameLanguage.FR -> "Annonces en main : +$pts points"
        GameLanguage.IT -> "Combinazioni in mano: +$pts punti"
    }

    fun declareCombosBtn(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Declare"
        GameLanguage.FR -> "Annoncer"
        GameLanguage.IT -> "Dichiara"
    }

    fun keepSecretBtn(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Keep secret"
        GameLanguage.FR -> "Garder secret"
        GameLanguage.IT -> "Tieni segreto"
    }

    fun mattoExchangeNote(team: Team, lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Matto debt (${teamLabel(team, lang)}): owes 1 cartaccia"
        GameLanguage.FR -> "Dette du Mat (${teamLabel(team, lang)}) : doit 1 carte"
        GameLanguage.IT -> "Scambio Matto (${teamLabel(team, lang)}): 1 cartaccia dovuta"
    }

    fun dealerMonteCappottoNote(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Cappotto: monte (and Matto) went to opponents"
        GameLanguage.FR -> "Cappotto : le monte (et le Mat) vont aux adversaires"
        GameLanguage.IT -> "Cappotto: monte (e Matto) vanno agli avversari"
    }

    fun declarationWinNote(seat: PlayerSeat, lang: GameLanguage): String {
        val name = seatName(seat, lang)
        return when (lang) {
            GameLanguage.EN -> "Won by declaration ($name)"
            GameLanguage.FR -> "Victoire sur annonce ($name)"
            GameLanguage.IT -> "Chiusura sull'accuso ($name)"
        }
    }

    fun yourTurnPrompt(ledSuit: Suit?, lang: GameLanguage): String {
        val suitTxt = ledSuit?.let { suitName(it, lang) }
        return when (lang) {
            GameLanguage.EN -> if (suitTxt == null) "Your lead" else "Follow $suitTxt"
            GameLanguage.FR -> if (suitTxt == null) "À vous de jouer" else "Suivez $suitTxt"
            GameLanguage.IT -> if (suitTxt == null) "Tocca a te" else "Rispondi a $suitTxt"
        }
    }

    fun infoTitle(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "About Carte Lunghe"
        GameLanguage.FR -> "À propos de Carte Lunghe"
        GameLanguage.IT -> "Sul Tarocchino Bolognese"
    }

    fun infoBody(lang: GameLanguage): List<Pair<String, String>> = when (lang) {
        GameLanguage.EN -> listOf(
            "Guccini & Bologna" to "Inspired by the Bolognese 62-card trick-taking game beloved by Francesco Guccini, who taught American students in Bologna and dreamed of seeing Tarocchino played in New York, London, and Paris.",
            "The 62-Card Deck" to "Shortened from the 78-card Italian tarot pack by removing numerals 2–5 from each suit: four suits of 10 cards (40) plus 22 Trionfi (21 trumps + Matto). Printed numerals appear only on Trionfi 5–16.",
            "Official Modes" to "Both Quattro Scartate (exactly 4 deals, one per dealer) and Ottocento (race to 800 points) follow the exact same official Bolognese rules and scoring.",
            "Pair Counting (87 + 6 = 93)" to "The 20 honors (Angelo, Mondo, Bégato, Matto, 4 Kings = 5; Queens = 4; Cavaliers = 3; Jacks = 2) score their value when paired with 1 cartaccia; the remaining 22 cartacce pair for 11 points = 87 card points + 6 for trick 15 = 93. Deal totals round to the nearest 5.",
            "Matto & Scartata" to "Matto never wins a trick and stays with its owner, who must give 1 cartaccia in return if opponents won the trick. The dealer's 2-card monte (no Kings or 4 Tarocchi) goes to the dealer's team only if they win at least 1 trick.",
            "Cricche & Sequenze" to "Declared in hand before trick 1 or scored in captured tricks: Cricche (Tarocchi 18/36, Kings 17/34, Queens 14/28, Cavaliers 13/26, Jacks 12/24; ×2 with 3+ = Criccone) and Sequenze (Aces, Moors, Grande, Suits: 10 points for 3, +5 each extra; ×2 with 3+). Bégato & Matto substitute and boost every Sequenza."
        )
        GameLanguage.FR -> listOf(
            "Guccini & Bologne" to "Inspiré du jeu bolonais à 62 cartes cher à Francesco Guccini, qui rêvait de voir le Tarocchino joué à New York, Londres et Paris.",
            "Le jeu de 62 cartes" to "Raccourci depuis 78 cartes en retirant les 2–5 de chaque couleur : 4 couleurs de 10 cartes (40) + 22 Trionfi (21 atouts + le Mat). Seuls les atouts 5–16 portent un chiffre.",
            "Modes officiels" to "Quatre Scartate (4 donnes exactes, une par donneur) et Ottocento (course à 800 points) suivent les mêmes règles officielles bolognaises.",
            "Comptage par paires (87 + 6 = 93)" to "20 honneurs (Angelo, Mondo, Bégato, Matto, 4 Rois = 5 ; Dames = 4 ; Cavaliers = 3 ; Valets = 2) comptent avec 1 cartaccia ; les 22 autres cartacce donnent 11 points = 87 + 6 (dernière levée) = 93. Total arrondi au multiple de 5.",
            "Mat & Scartata" to "Le Mat reste à son joueur mais oblige à rendre 1 cartaccia si l'adversaire gagne la levée. L'écart du donneur (hors Rois et 4 Tarocchi) revient à son équipe seulement si elle fait au moins 1 levée.",
            "Cricche & Sequenze" to "En main avant la levée 1 ou dans les levées prises : Cricche (Tarocchi 18/36, Rois 17/34, Dames 14/28, Cavaliers 13/26, Valets 12/24 ; ×2 dès 3 = Criccone) et Sequenze (As, Maures, Grande, Couleurs : 10 points pour 3, +5 par carte ; ×2 dès 3). Bégato et Mat remplacent et renforcent chaque Sequenza."
        )
        GameLanguage.IT -> listOf(
            "Guccini e Bologna" to "Ispirato al gioco bolognese da 62 carte amato da Francesco Guccini, che sognava il Tarocchino giocato a New York, Londra e Parigi.",
            "Il mazzo da 62 carte" to "Ridotto dalle 78 carte eliminando i 2–5 di ogni seme: quattro semi da 10 carte (40) più 22 Trionfi (21 trionfi + Matto). Solo i Trionfi 5–16 hanno il numero stampato.",
            "Modalità ufficiali" to "Sia Quattro Scartate (esattamente 4 smazzate, una per mazziere) sia Ottocento (sfida agli 800 punti) seguono lo stesso regolamento ufficiale bolognese.",
            "Conteggio a coppie (87 + 6 = 93)" to "I 20 onori (Angelo, Mondo, Bégato, Matto, 4 Re = 5; Regine = 4; Cavalli = 3; Fanti = 2) valgono abbinati a 1 cartaccia; le altre 22 cartacce danno 11 punti = 87 + 6 (ultima presa) = 93. Totale arrotondato al 5.",
            "Matto e Scartata" to "Il Matto resta a chi lo gioca, ma se la presa è degli avversari si deve cedere 1 cartaccia. Il monte del mazziere (niente Re né 4 Tarocchi) va alla sua coppia solo se vince almeno 1 presa.",
            "Cricche e Sequenze" to "Dichiarate in mano prima della prima presa o conteggiate nelle prese fatte: Cricche (Tarocchi 18/36, Re 17/34, Regine 14/28, Cavalli 13/26, Fanti 12/24; ×2 da 3 = Criccone) e Sequenze (Assi, Mori, Grande, Semi: 10 punti da 3, +5 ogni carta; ×2 da 3). Bégato e Matto sostituiscono e potenziano ogni Sequenza."
        )
    }

    fun trickReasonText(reasonCode: String, lang: GameLanguage): String = when (reasonCode) {
        "trumped" -> when (lang) {
            GameLanguage.EN -> "trumped"
            GameLanguage.FR -> "coupé à l'atout"
            GameLanguage.IT -> "tagliato di trionfo"
        }
        "last_moro_tie" -> when (lang) {
            GameLanguage.EN -> "last Moro wins tie"
            GameLanguage.FR -> "dernier Maure gagne l'égalité"
            GameLanguage.IT -> "ultimo Moro vince la parità"
        }
        "only_non_matto" -> when (lang) {
            GameLanguage.EN -> "Matto kept by owner"
            GameLanguage.FR -> "Mat gardé par son joueur"
            GameLanguage.IT -> "Matto trattenuto dal proprietario"
        }
        else -> when (lang) {
            GameLanguage.EN -> "followed suit"
            GameLanguage.FR -> "a suivi la couleur"
            GameLanguage.IT -> "ha risposto al seme"
        }
    }

    fun combinationName(entry: CombinationEntry, lang: GameLanguage): String {
        val label = when (entry.kind) {
            "TAROCCHI" -> when (lang) { GameLanguage.EN -> "Tarocchi"; GameLanguage.FR -> "Tarocchi"; GameLanguage.IT -> "Tarocchi" }
            "RE" -> when (lang) { GameLanguage.EN -> "Kings"; GameLanguage.FR -> "Rois"; GameLanguage.IT -> "Re" }
            "REGINA" -> when (lang) { GameLanguage.EN -> "Queens"; GameLanguage.FR -> "Dames"; GameLanguage.IT -> "Regine" }
            "CAVALLO" -> when (lang) { GameLanguage.EN -> "Cavaliers"; GameLanguage.FR -> "Cavaliers"; GameLanguage.IT -> "Cavalli" }
            "FANTE" -> when (lang) { GameLanguage.EN -> "Jacks"; GameLanguage.FR -> "Valets"; GameLanguage.IT -> "Fanti" }
            "ASSI" -> when (lang) { GameLanguage.EN -> "Aces"; GameLanguage.FR -> "As"; GameLanguage.IT -> "Assi" }
            "MORI" -> when (lang) { GameLanguage.EN -> "Moors"; GameLanguage.FR -> "Maures"; GameLanguage.IT -> "Mori" }
            "GRANDE" -> "Grande"
            "DENARI" -> suitName(Suit.DENARI, lang)
            "COPPE" -> suitName(Suit.COPPE, lang)
            "SPADE" -> suitName(Suit.SPADE, lang)
            "BASTONI" -> suitName(Suit.BASTONI, lang)
            else -> entry.kind
        }
        return "${entry.count} $label"
    }

    fun dealEndTitle(deal: Int, lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Deal $deal Complete"
        GameLanguage.FR -> "Donne $deal terminée"
        GameLanguage.IT -> "Smazzata $deal conclusa"
    }

    fun matchEndTitle(noiWon: Boolean, draw: Boolean, lang: GameLanguage): String = when {
        draw -> when (lang) {
            GameLanguage.EN -> "Honors Even!"
            GameLanguage.FR -> "Égalité !"
            GameLanguage.IT -> "Parità!"
        }
        noiWon -> when (lang) {
            GameLanguage.EN -> "Victory!"
            GameLanguage.FR -> "Victoire !"
            GameLanguage.IT -> "Vittoria!"
        }
        else -> when (lang) {
            GameLanguage.EN -> "Opponents Win the Round"
            GameLanguage.FR -> "Eux remportent la partie"
            GameLanguage.IT -> "Vincono Loro"
        }
    }

    fun nextDealBtn(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Next Deal"
        GameLanguage.FR -> "Donne suivante"
        GameLanguage.IT -> "Prossima smazzata"
    }

    fun newMatchBtn(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "New Match (4 Deals)"
        GameLanguage.FR -> "Nouvelle partie (4 donnes)"
        GameLanguage.IT -> "Nuova partita (4 scartate)"
    }

    fun cardPointsLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Card points"
        GameLanguage.FR -> "Points cartes"
        GameLanguage.IT -> "Punti carte"
    }

    fun lastTrickBonusLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Last trick (+6)"
        GameLanguage.FR -> "Dernière levée (+6)"
        GameLanguage.IT -> "Ultima presa (+6)"
    }

    fun declaredTitle(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Declared"
        GameLanguage.FR -> "Annonces"
        GameLanguage.IT -> "Dichiarati"
    }

    fun capturedCombosLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Captured"
        GameLanguage.FR -> "Prises"
        GameLanguage.IT -> "In presa"
    }

    fun rawTotalLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Raw total"
        GameLanguage.FR -> "Total brut"
        GameLanguage.IT -> "Totale lordo"
    }

    fun roundedLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Rounded (5)"
        GameLanguage.FR -> "Arrondi (5)"
        GameLanguage.IT -> "Arrotondato (5)"
    }

    fun closeLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Close"
        GameLanguage.FR -> "Fermer"
        GameLanguage.IT -> "Chiudi"
    }

    fun cardsCountLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Cards"
        GameLanguage.FR -> "Cartes"
        GameLanguage.IT -> "Carte"
    }

    fun soundLabel(muted: Boolean, lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> if (muted) "Unmute audio" else "Mute audio"
        GameLanguage.FR -> if (muted) "Activer le son" else "Couper le son"
        GameLanguage.IT -> if (muted) "Attiva audio" else "Disattiva audio"
    }

    fun infoTabHistoryLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Rules & History"
        GameLanguage.FR -> "Règles & Histoire"
        GameLanguage.IT -> "Storia e Regole"
    }

    fun infoTabDeckAtlasLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Card Atlas (62)"
        GameLanguage.FR -> "Atlas des cartes (62)"
        GameLanguage.IT -> "Atlante Carte (62)"
    }

    fun atlasHintLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Ordered left-to-right from strongest to weakest in each suit (red & black numerals are inverted)."
        GameLanguage.FR -> "Classées de la plus forte à la plus faible (les chiffres rouges et noirs sont inversés)."
        GameLanguage.IT -> "Ordinate da sinistra a destra dalla più forte alla più debole (nei semi rossi e neri i numeri sono invertiti)."
    }

    fun mattoSpecialAtlasTag(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Special"
        GameLanguage.FR -> "Spécial"
        GameLanguage.IT -> "Speciale"
    }

    fun ottocentoBadge(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "800 POINTS"
        GameLanguage.FR -> "800 POINTS"
        GameLanguage.IT -> "800 PUNTI"
    }

    fun atlasPointsLabel(card: TarocchinoCard, lang: GameLanguage): String = when {
        card.isMatto -> mattoSpecialAtlasTag(lang)
        card.isSpecialHonor -> "${card.honorValue} ${if (lang == GameLanguage.IT) "punti" else "points"}"
        else -> when (lang) {
            GameLanguage.EN -> "½ point"
            GameLanguage.FR -> "½ point"
            GameLanguage.IT -> "½ punto"
        }
    }

    fun infoRedSuitOrder(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Red (Coins, Cups): King > Queen > Cavalier > Jack > Ace > 6 > 7 > 8 > 9 > 10"
        GameLanguage.FR -> "Rouges (Deniers, Coupes) : Roi > Dame > Cavalier > Valet > As > 6 > 7 > 8 > 9 > 10"
        GameLanguage.IT -> "Rossi (Denari, Coppe): Re > Regina > Cavallo > Fante > Asso > 6 > 7 > 8 > 9 > 10"
    }

    fun infoBlackSuitOrder(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Black (Swords, Batons): King > Queen > Cavalier > Jack > 10 > 9 > 8 > 7 > 6 > Ace"
        GameLanguage.FR -> "Noirs (Épées, Bâtons) : Roi > Dame > Cavalier > Valet > 10 > 9 > 8 > 7 > 6 > As"
        GameLanguage.IT -> "Neri (Spade, Bastoni): Re > Regina > Cavallo > Fante > 10 > 9 > 8 > 7 > 6 > Asso"
    }

    fun infoTrionfiOrder(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Trionfi: Angelo > Mondo > Sole > Luna > 16..5 > 4 Moors (last wins tie) > Bégato | Matto"
        GameLanguage.FR -> "Trionfi : Angelo > Mondo > Sole > Luna > 16..5 > 4 Maures (dernier gagne) > Bégato | Matto"
        GameLanguage.IT -> "Trionfi: Angelo > Mondo > Sole > Luna > 16..5 > 4 Mori (vince l'ultimo) > Bégato | Matto"
    }

    fun infoScoringFormula(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Scoring: 87 card points (pair counting) + 6 last trick = 93 + Cricche & Sequenze → rounded to 5"
        GameLanguage.FR -> "Décompte : 87 points de cartes (paires) + 6 dernière levée = 93 + Cricche & Sequenze → arrondi à 5"
        GameLanguage.IT -> "Punteggio: 87 punti carte (a coppie) + 6 ultima presa = 93 + Cricche e Sequenze → arrotondato a 5"
    }

    const val ACADEMY_URL = "https://www.tarocchinobolognese.it"

    fun academyLinkTitle(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Want to play with humans? :)"
        GameLanguage.FR -> "Envie de jouer avec des humains ? :)"
        GameLanguage.IT -> "Vuoi giocare con umani? :)"
    }

    fun academyLinkBody(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Visit the Accademia del Tarocchino Bolognese for official rules, clubs, and live play."
        GameLanguage.FR -> "Découvrez l'Accademia del Tarocchino Bolognese : règles officielles, clubs et parties en ligne."
        GameLanguage.IT -> "Scopri l'Accademia del Tarocchino Bolognese: regolamento ufficiale, circoli e partite dal vivo."
    }

    fun academyLinkBtn(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "tarocchinobolognese.it ↗"
        GameLanguage.FR -> "tarocchinobolognese.it ↗"
        GameLanguage.IT -> "tarocchinobolognese.it ↗"
    }
}

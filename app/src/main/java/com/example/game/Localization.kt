package com.example.game

data class LocalizedPhrase(
    val bolognese: String,
    val subtitle: String
)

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
                    GameLanguage.EN -> "Moor (equal rank; 1st wins)"
                    GameLanguage.FR -> "Maure (rang égal ; 1er gagne)"
                    GameLanguage.IT -> "Moro (pari grado; vince il 1°)"
                }
                TrionfoKind.BEGATO -> when (lang) {
                    GameLanguage.EN -> "Bagatto / Magician (lowest)"
                    GameLanguage.FR -> "le Bateleur (le plus bas)"
                    GameLanguage.IT -> "Bagatto (il più basso)"
                }
                TrionfoKind.MATTO -> when (lang) {
                    GameLanguage.EN -> "Fool (never wins or captured)"
                    GameLanguage.FR -> "le Mat (jamais pris)"
                    GameLanguage.IT -> "Matto (non prende né è preso)"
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

    fun osteriaPhrase(key: OsteriaPhraseKey, lang: GameLanguage): LocalizedPhrase = when (key) {
        OsteriaPhraseKey.SOCCIA -> LocalizedPhrase(
            "Sòccia!",
            when (lang) {
                GameLanguage.EN -> "Whoa! What a trump cut!"
                GameLanguage.FR -> "Oh là ! Quelle coupe !"
                GameLanguage.IT -> "Accidenti! Che taglio!"
            }
        )
        OsteriaPhraseKey.VEZ -> LocalizedPhrase(
            "Vèz!",
            when (lang) {
                GameLanguage.EN -> "Hey friend, nice play!"
                GameLanguage.FR -> "Bien joué, l'ami !"
                GameLanguage.IT -> "Amico, bella giocata!"
            }
        )
        OsteriaPhraseKey.POLLEG -> LocalizedPhrase(
            "Polleg!",
            when (lang) {
                GameLanguage.EN -> "Easy does it, big trick!"
                GameLanguage.FR -> "Doucement, belle levée !"
                GameLanguage.IT -> "Calma, bella presa!"
            }
        )
        OsteriaPhraseKey.COPRIRSI_MATTO -> LocalizedPhrase(
            "Coprirsi il Matto!",
            when (lang) {
                GameLanguage.EN -> "Covering the Fool safely!"
                GameLanguage.FR -> "On couvre le Mat !"
                GameLanguage.IT -> "Il Matto torna a casa!"
            }
        )
        OsteriaPhraseKey.SALVARE_BEGATO -> LocalizedPhrase(
            "Salvare il Bégato!",
            when (lang) {
                GameLanguage.EN -> "Saving the Bagatto!"
                GameLanguage.FR -> "On sauve le Bateleur !"
                GameLanguage.IT -> "Bégato in salvo!"
            }
        )
        OsteriaPhraseKey.STRISCIAR_TRIONFI -> LocalizedPhrase(
            "Strisciar trionfi!",
            when (lang) {
                GameLanguage.EN -> "Leading a low trump!"
                GameLanguage.FR -> "Petit atout pour sonder !"
                GameLanguage.IT -> "Trionfo basso d'assaggio!"
            }
        )
        OsteriaPhraseKey.ROMPERE_CRICCONE -> LocalizedPhrase(
            "Rompere il criccone!",
            when (lang) {
                GameLanguage.EN -> "Breaking their strong suit!"
                GameLanguage.FR -> "On casse leur groupe fort !"
                GameLanguage.IT -> "Spezziamo il criccone!"
            }
        )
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
            GameLanguage.EN -> "Classic 4 deals • one per dealer • highest score wins"
            GameLanguage.FR -> "4 donnes classiques • une par donneur • meilleur score"
            GameLanguage.IT -> "4 smazzate classiche • una per mazziere • chi ha più punti vince"
        }
        GameMode.OTTOCENTO -> when (lang) {
            GameLanguage.EN -> "Traditional Bolognese race • first team to 800 points"
            GameLanguage.FR -> "Course bolognaise traditionnelle • première équipe à 800 pts"
            GameLanguage.IT -> "Sfida tradizionale bolognese • vince chi arriva per primo a 800"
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

    fun tapLitCardHint(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Tap a lit card to play"
        GameLanguage.FR -> "Touchez une carte éclairée"
        GameLanguage.IT -> "Tocca una carta illuminata"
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
            GameLanguage.EN -> "Hard (MC)"
            GameLanguage.FR -> "Difficile (MC)"
            GameLanguage.IT -> "Difficile (MC)"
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

    fun demoMatchBtn(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Demo match"
        GameLanguage.FR -> "Partie simulée"
        GameLanguage.IT -> "Partita simulata"
    }

    fun demoBadge(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "DEMO • 4 BOTS"
        GameLanguage.FR -> "DÉMO • 4 BOTS"
        GameLanguage.IT -> "SIMULAZIONE • 4 BOT"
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
        GameLanguage.EN -> "Auto-move uses Hard (MC) suggestions when you're unsure"
        GameLanguage.FR -> "Coup auto utilise l'IA Difficile (MC) pour vous aider"
        GameLanguage.IT -> "Mossa auto usa i suggerimenti Difficile (MC) se sei indeciso"
    }

    fun humanLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Human"
        GameLanguage.FR -> "Humain"
        GameLanguage.IT -> "Umano"
    }

    fun difficultyShortHint(diff: BotDifficulty, lang: GameLanguage): String = when (diff) {
        BotDifficulty.EASY -> when (lang) {
            GameLanguage.EN -> "Heuristic"
            GameLanguage.FR -> "Heuristique"
            GameLanguage.IT -> "Casuale"
        }
        BotDifficulty.MEDIUM -> when (lang) {
            GameLanguage.EN -> "Counting"
            GameLanguage.FR -> "Comptage"
            GameLanguage.IT -> "Tattico"
        }
        BotDifficulty.HARD -> "Monte Carlo"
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
        GameSpeed.OSTERIA -> "Osteria"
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

    fun dealSelectedLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Deal & Play"
        GameLanguage.FR -> "Distribuer"
        GameLanguage.IT -> "Dai le carte"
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
        GameLanguage.EN -> "Return to the device or TV home screen."
        GameLanguage.FR -> "Revenir à l'écran d'accueil."
        GameLanguage.IT -> "Tornare alla schermata home della TV o del dispositivo."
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

    fun dealerTag(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Dealer"
        GameLanguage.FR -> "Donneur"
        GameLanguage.IT -> "Mazziere"
    }

    fun tavernFlavorLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Tavern flavor"
        GameLanguage.FR -> "Saveur d'osteria"
        GameLanguage.IT -> "Sapore d'osteria"
    }

    fun accusiToggleLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Accusi bonus"
        GameLanguage.FR -> "Annonces (Accusi)"
        GameLanguage.IT -> "Accusi"
    }

    fun lastTrickLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Last Trick"
        GameLanguage.FR -> "Dernière levée"
        GameLanguage.IT -> "Ultima presa"
    }

    fun discardPrompt(remaining: Int, lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Scartata: choose $remaining card(s) to put in your pile (no Kings or Trumps)"
        GameLanguage.FR -> "Scartata : écartez $remaining carte(s) (hors Rois et Atouts)"
        GameLanguage.IT -> "Scartata: scegli $remaining cart${if (remaining == 1) "a" else "e"} (niente Re o Trionfi)"
    }

    fun autoDiscardBtn(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Auto"
        GameLanguage.FR -> "Auto"
        GameLanguage.IT -> "Auto"
    }

    fun confirmDiscardBtn(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Discard 2"
        GameLanguage.FR -> "Écarter 2"
        GameLanguage.IT -> "Scarta 2"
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
            "The 62-Card Deck" to "Shortened from the 78-card Italian tarot pack by removing numerals 2, 3, 4, and 5 from each suit. Four suits of 10 cards (40) plus 22 Trionfi (21 trumps + Matto).",
            "1725 & Late 18th c." to "The four Moors (Mori) replaced the four Popes (Papi) in 1725 under Cardinal Legate Tommaso Ruffo. Printed numerals 5–16 and double-ended figures arrived in the late 18th century; Bégato, Mori, Luna, Sole, Mondo, Angelo, and Matto remain unnumbered.",
            "Five Traditional Games" to "The same deck is used for Ottocento, Mattazza, Millone, Terziglio, and Centocinquanta. This app plays the classic 4-player partnership format across 4 deals (\"4 scartate\", one deal per dealer).",
            "Scoring Invariant (99)" to "Cards sum strictly to 93 (Angelo/Mondo/Bégato/Matto/Kings = 5, Queens = 4, Cavaliers = 3, Jacks = 2, plus 17 designated 1-pt cards: 4 Mori, Sole, Luna, Trionfi 10–16, and 4 Aces) + 6 pts for trick 15 = 99 every deal. Optional Accusi bonuses are tracked separately."
        )
        GameLanguage.FR -> listOf(
            "Guccini & Bologne" to "Inspiré du jeu bolonais à 62 cartes cher au chanteur Francesco Guccini, qui enseignait à des étudiants américains à Bologne et rêvait de voir le Tarocchino joué à New York, Londres et Paris.",
            "Le jeu de 62 cartes" to "Raccourci depuis le tarot de 78 cartes en retirant les 2, 3, 4 et 5 de chaque couleur. Quatre couleurs de 10 cartes (40) plus 22 Trionfi (21 atouts + le Mat).",
            "1725 & fin XVIIIe" to "Les quatre Maures (Mori) ont remplacé les quatre Papes en 1725 sous le légat Tommaso Ruffo. Les chiffres 5–16 et les figures à double tête datent de la fin du XVIIIe siècle ; Bégato, Mori, Luna, Sole, Mondo, Angelo et Matto restent non numérotés.",
            "Cinq jeux traditionnels" to "Ce même jeu sert pour l'Ottocento, la Mattazza, le Millone, le Terziglio et le Centocinquanta. Cette application joue le format classique à 4 joueurs en équipes sur 4 donnes (« 4 scartate »).",
            "Invariant de score (99)" to "Les 62 cartes valent exactement 93 pts + 6 pts pour la 15e levée = 99 à chaque donne. Les annonces (Accusi) optionnelles sont comptées séparément."
        )
        GameLanguage.IT -> listOf(
            "Guccini e Bologna" to "Ispirato al tradizionale gioco bolognese da 62 carte amato da Francesco Guccini, che insegnava a studenti americani a Bologna e sognava il Tarocchino giocato a New York, Londra e Parigi.",
            "Il mazzo da 62 carte" to "Ridotto dalle 78 carte originarie eliminando i 2, 3, 4 e 5 di ogni seme: quattro semi da 10 carte (40) più 22 Trionfi (21 briscole + il Matto).",
            "1725 e fine Settecento" to "I quattro Mori sostituirono i quattro Papi nel 1725 sotto il legato Tommaso Ruffo. I numeri 5–16 e le figure a due teste arrivarono a fine Settecento; Bégato, Mori, Luna, Sole, Mondo, Angelo e Matto restano senza numero.",
            "Cinque giochi tradizionali" to "Con lo stesso mazzo si giocano Ottocento, Mattazza, Millone, Terziglio e Centocinquanta. Questa app gioca la classica sfida a coppie in 4 smazzate (\"4 scartate\", una per mazziere).",
            "Invariante di punteggio (99)" to "Le 62 carte sommano esattamente 93 punti + 6 punti per l'ultima presa = 99 ogni smazzata. Gli eventuali Accusi sono conteggiati separatamente."
        )
    }

    fun trickReasonText(reasonCode: String, lang: GameLanguage): String = when (reasonCode) {
        "trumped" -> when (lang) {
            GameLanguage.EN -> "trumped"
            GameLanguage.FR -> "coupé à l'atout"
            GameLanguage.IT -> "tagliato di trionfo"
        }
        "first_moro_tie" -> when (lang) {
            GameLanguage.EN -> "first Moro wins tie"
            GameLanguage.FR -> "1er Maure gagne l'égalité"
            GameLanguage.IT -> "primo Moro vince la parità"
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

    fun accusoName(kind: String, count: Int, lang: GameLanguage): String {
        val label = when (kind) {
            "RE" -> when (lang) { GameLanguage.EN -> "Kings"; GameLanguage.FR -> "Rois"; GameLanguage.IT -> "Re" }
            "REGINA" -> when (lang) { GameLanguage.EN -> "Queens"; GameLanguage.FR -> "Dames"; GameLanguage.IT -> "Regine" }
            "CAVALLO" -> when (lang) { GameLanguage.EN -> "Cavaliers"; GameLanguage.FR -> "Cavaliers"; GameLanguage.IT -> "Cavalli" }
            "FANTE" -> when (lang) { GameLanguage.EN -> "Jacks"; GameLanguage.FR -> "Valets"; GameLanguage.IT -> "Fanti" }
            "ASSO" -> when (lang) { GameLanguage.EN -> "Aces"; GameLanguage.FR -> "As"; GameLanguage.IT -> "Assi" }
            "MORO" -> when (lang) { GameLanguage.EN -> "Moors"; GameLanguage.FR -> "Maures"; GameLanguage.IT -> "Mori" }
            else -> kind
        }
        return "$count $label"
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
            GameLanguage.EN -> "Victory at the Osteria!"
            GameLanguage.FR -> "Victoire à l'Osteria !"
            GameLanguage.IT -> "Vittoria all'Osteria!"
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
        GameLanguage.EN -> "Card pts"
        GameLanguage.FR -> "Pts cartes"
        GameLanguage.IT -> "Punti carte"
    }

    fun lastTrickBonusLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Last trick (+6)"
        GameLanguage.FR -> "Dernière levée (+6)"
        GameLanguage.IT -> "Ultima presa (+6)"
    }

    fun dealTotalLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Deal total"
        GameLanguage.FR -> "Total donne"
        GameLanguage.IT -> "Totale smazzata"
    }

    fun matchTotalLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Match total"
        GameLanguage.FR -> "Total partie"
        GameLanguage.IT -> "Totale partita"
    }

    fun tricksLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Trick"
        GameLanguage.FR -> "Levée"
        GameLanguage.IT -> "Presa"
    }

    fun debugTitle(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Debug & Auto-Play"
        GameLanguage.FR -> "Debug & Auto-Jeu"
        GameLanguage.IT -> "Debug e Auto-Gioco"
    }

    fun closeLabel(lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "Close"
        GameLanguage.FR -> "Fermer"
        GameLanguage.IT -> "Chiudi"
    }

    fun cardsCountLabel(n: Int, lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> "$n cards"
        GameLanguage.FR -> "$n cartes"
        GameLanguage.IT -> "$n carte"
    }

    fun soundLabel(muted: Boolean, lang: GameLanguage): String = when (lang) {
        GameLanguage.EN -> if (muted) "Unmute audio" else "Mute audio"
        GameLanguage.FR -> if (muted) "Activer le son" else "Couper le son"
        GameLanguage.IT -> if (muted) "Attiva audio" else "Disattiva audio"
    }
}

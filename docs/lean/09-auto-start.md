# 09 — Offer to start automatically

## Goal

The owner wants Guard to start by itself. Android already does this for a VPN app through
**Always-on VPN**: it starts Guard when the phone turns on and restarts it if it stops. Guard
supports it already (spec 01's `AlwaysOn` card). What is missing is telling the owner it exists. No
boot receiver, no new permission.

## The card

`HomeCard.AutoStart`, in the Cyan accent, is shown when protection is on (`Protected`) and Always-on
is **not** set, after any notifications card. Once Always-on is set, the existing `AlwaysOn` card
replaces it. It is not shown in any other state: the owner starts Guard first.

Its button is the existing `card_vpn_settings_action` and opens `Settings.ACTION_VPN_SETTINGS`, like
the `AlwaysOn` card.

| Key | Danish | English |
|---|---|---|
| card_auto_start_title | Start automatisk | Start automatically |
| card_auto_start_body | Vil du have Guard til at starte, når telefonen tænder, og blive ved med at køre? Tryk på "Åbn VPN-indstillinger", tryk på tandhjulet ved Guard, og slå "Altid aktiveret VPN" til. | Want Guard to start when the phone turns on and keep running? Tap "Open VPN settings", tap the gear next to Guard, and turn on "Always-on VPN". |

## Tests

`ui/HomeUiTest`: `autoStartOfferedOnlyWhenProtectedWithoutAlwaysOn`; `protectedWords` and
`notificationsCardWhenRefused` now expect the card. `buildSmoke` is the gate.

## Checked by hand on the owner's phone

Start protection and see the card; follow it and turn on Always-on; back in Guard, the card is
replaced by "Altid aktiveret VPN er slået til"; restart the phone, and Guard is protecting without
being opened.

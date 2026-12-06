# Roham simple mode

Roham is Persian-first and simple by default. A person with no agent
knowledge should be able to install it, open it, and talk in Persian with no
manual setup. This page records how simple mode works and what it does not do.

## What a fresh install sees

1. **One welcome page.** The Roham face, one line, the language choice with
   Persian pre-selected, and one Start button. Tapping Start applies the chosen
   language at once and moves to the regular setup (sign in, hands, meet the
   agent). On Android 13 and newer the language applies live; on older Android
   the activity restarts once into the chosen language.
2. **The regular setup, unchanged.** Sign in stays the door to the relay's
   free allowance, and hands stay a skippable permission page. Simple mode
   does not invent a guest allowance: there is none in the app or the relay.
3. **Chat in Persian.** The default soul is Roham, Persian-first
   (`docs/roham-character-sheet.md`), and the default Gemini model is
   gemini-3.1-pro-preview.

## Settings

Simple mode is on by default and shows a short list: language, hands, model,
about. Everything else sits one tap away under Advanced settings, which opens
the full settings for that visit. Nothing is removed and no setting is hidden
forever.

The flag lives in the `nanomuse` preferences as `simple.enabled`
(`io.github.nanomuse.simple.SimpleMode`). The welcome page is shown once per
install (`simple.setup_seen`).

## What simple mode does not solve

- **Sign in still needs an email address.** SMS codes reach mainland-China
  numbers only, so an Iranian user signs in by email, then a code. The
  sign-in screen says so and points to email.
- **The relay does not serve Gemini.** The relay's menu is Qianfan DeepSeek
  and Qwen only, so the relay default is the relay's recommended chat model,
  not Gemini. Hands use the relay's sighted model by default, or a
  vision-capable model from a provider of the person's own (direct Gemini
  with a key, for example). Any claim that the relay serves Gemini is wrong:
  the 404 Kamal saw came from the direct Gemini provider, not the relay.
- **Hands still need two system permissions** (accessibility and drawing over
  other apps). The setup page asks for them and is skippable.
- **Speed was not measured on a real phone.** The slow answers most likely
  came from the retired Pro model and its thinking floor, plus the long
  default prompt. The new default model and soul address both, but latency
  from Iran to Google is unverified and only a phone test can confirm it.

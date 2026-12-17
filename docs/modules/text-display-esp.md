# Text Display ESP

<div class="overview" markdown>

|Overview||
|-|-|
|:material-tag: **Category**|[Render](index.md#render)|
|:material-emoticon-devil: **Cheat?**|[No](../faq.md#cheats)|

</div>

Text Display ESP forces text display entities to render through walls and entities, like an ESP
for text.

It works by enabling the see-through flag that text displays already support, so the text keeps
its normal position, rotation, scale, alignment and colors - it is simply drawn without a depth
test. The background of the text is made see-through as well.

If a text display uses multiple lines or a background color set by the server, those stay intact.

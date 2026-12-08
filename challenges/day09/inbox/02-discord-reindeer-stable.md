# #reindeer-stable (Discord export)

**Comet** (Reindeer Stable, night shift), 14 Nov, 22:47
> who changed the ledger again?? half of tonight's lines didn't load

**Holly**, 14 Nov, 22:51
> not us, we haven't merged anything this week. which lines?

**Comet**, 14 Nov, 22:55
> TRK lines. someone's test branch wrote `TRK` instead of `TRK_MAGIC`. our night script reads every line as
> `date;gift id;code` and only keeps the codes it knows. anything else is dropped. no error, nothing. the gift just
> isn't on the reindeer's list
> last year we lost 300 tracking tags like that

**Holly**, 14 Nov, 22:58
> ouch. so the format and the codes are frozen?

**Comet**, 14 Nov, 23:02
> frozen. never rename a code. if you need a NEW one, tell us here at least two days before the night, we add it to
> the script by hand. no message, no deliveries on that code

**Comet**, 14 Nov, 23:03
> and don't touch the truck. the magic truck carries the tracking tag, every gift that leaves gets one, always the
> last line. even the e-mails

**Dasher**, 14 Nov, 23:10
> 🦌 can someone fix the hay schedule bot too, it pinged me at 3am

**Comet**, 14 Nov, 23:11
> different channel Dasher

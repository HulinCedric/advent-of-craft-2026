from typing import TextIO

from post_office.catalog import Catalog
from post_office.names import key
from post_office.run_folder import RunFolder


class Slips:
    def __init__(self, run: RunFolder, catalog: Catalog):
        self._run = run
        self._catalog = catalog

    def stamp(self, child: str, town: str, gift: str, workshop: str, out: TextIO, err: TextIO) -> int:
        toy = self._catalog.canonical(gift)
        found = self._catalog.find(toy)
        price = f"{found.price} snow-coins" if found else "price unknown"

        self._run.write(
            self._run.slips, key(child, town), f"child={child}\ntown={town}\ngift={toy}\nworkshop={workshop}\n"
        )

        print(f"Stamped: {toy} for {child} ({town}), built by {workshop}. {price}.", file=out)
        return 0

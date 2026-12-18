// The town archive keeps Alberon's night notes. It belongs to another team; this is a local stand-in for it.

const INDEX_REBUILD_MS = 800;

const sleep = (ms: number) => new Promise((resolve) => setTimeout(resolve, ms));

export class TownArchive {
  private readonly notes = new Map<string, string>();
  private indexed: boolean;

  constructor(options: { indexed: boolean }) {
    this.indexed = options.indexed;
  }

  notesOf(systemId: string): string {
    return this.notes.get(systemId) ?? "";
  }

  async write(systemId: string, text: string): Promise<void> {
    if (!this.indexed) {
      this.indexed = true;
      await sleep(INDEX_REBUILD_MS);
    }
    this.notes.set(systemId, text);
  }
}

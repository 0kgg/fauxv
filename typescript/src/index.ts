import chalk from "chalk";
import { Listr } from "listr2";

const PACKAGES: ReadonlyArray<readonly [string, string]> = [
  ["numpy", "1.26.4"],
  ["pandas", "2.2.1"],
  ["requests", "2.31.0"],
  ["click", "8.1.7"],
  ["rich", "13.7.1"],
  ["pydantic", "2.6.4"],
  ["httpx", "0.27.0"],
  ["fastapi", "0.110.0"],
  ["uvicorn", "0.29.0"],
  ["orjson", "3.9.15"],
] as const;

const sleep = (ms: number): Promise<void> =>
  new Promise((resolve) => setTimeout(resolve, ms));

async function main(): Promise<void> {
  const tasks = new Listr(
    [
      {
        title: "Resolving dependencies...",
        task: async (_ctx, task) => {
          const start = Date.now();
          await sleep(1200);
          const elapsed = ((Date.now() - start) / 1000).toFixed(2);
          task.title = `Resolved ${PACKAGES.length} packages ${chalk.dim(
            `in ${elapsed}s`,
          )}`;
        },
      },
    ],
    {
      concurrent: false,
      rendererOptions: { collapseErrors: false },
    },
  );

  await tasks.run();

  console.log(`Downloaded ${PACKAGES.length} packages ${chalk.dim("in 234ms")}`);
  console.log(`Installed ${PACKAGES.length} packages ${chalk.dim("in 567ms")}`);

  for (const [name, version] of PACKAGES) {
    console.log(` ${chalk.green("+")} ${name}${chalk.dim(`==${version}`)}`);
    await sleep(70);
  }
}

main().catch((err: unknown) => {
  console.error(err);
  process.exit(1);
});

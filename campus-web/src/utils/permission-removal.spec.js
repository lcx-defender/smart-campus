import { describe, expect, it } from 'vitest'
import { existsSync, readFileSync, readdirSync } from 'node:fs'
import { extname, join, resolve } from 'node:path'

const collectSourceFiles = directory => readdirSync(directory, { withFileTypes: true }).flatMap(entry => {
  const path = join(directory, entry.name)
  if (entry.isDirectory()) return collectSourceFiles(path)
  return ['.js', '.vue'].includes(extname(entry.name)) ? [path] : []
})

describe('frontend permission utility removal contract', () => {
  it('removes permission.js and all checkPermi/checkRole references', () => {
    const sourceRoot = resolve(process.cwd(), 'src')
    expect(existsSync(join(sourceRoot, 'utils/permission.js'))).toBe(false)

    const references = collectSourceFiles(sourceRoot)
      .filter(path => !path.endsWith('.spec.js'))
      .filter(path => /checkPermi|checkRole|utils[\\/]permission/.test(readFileSync(path, 'utf8')))

    expect(references).toEqual([])
  })
})

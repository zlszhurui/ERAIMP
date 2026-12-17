export interface Adapter {
  id?: number
  adapterCode: string
  adapterName: string
  manufacturer: string
  robotModel: string
  protocolType: string
  adapterType: string
  version?: string
  filePath?: string
  fileName?: string
  fileSize?: number
  entryClass?: string
  configSchema?: string
  status?: string
  description?: string
  createdAt?: string
  updatedAt?: string
}

export interface AdapterQuery {
  pageNum: number
  pageSize: number
  adapterName?: string
  manufacturer?: string
  robotModel?: string
  protocolType?: string
  status?: string
}

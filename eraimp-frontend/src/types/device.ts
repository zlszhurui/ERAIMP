export interface Device {
  id: number
  deviceCode: string
  deviceName: string
  deviceType: string
  subType?: string
  deviceSubtype?: string
  brand?: string
  model?: string
  serialNumber?: string
  areaId?: number
  ipAddress?: string
  port?: number
  protocolType?: string
  rosDomainId?: number
  rosNodeName?: string
  mqttClientId?: string
  firmwareVersion?: string
  lastHeartbeatAt?: string
  status: string
  faultCode?: string
  batteryLevel?: number
  taskStatus?: number
  productId?: number
  installTime?: string
  responsiblePerson?: string
  createdAt?: string
  updatedAt?: string
}

export interface DeviceQuery {
  pageNum: number
  pageSize: number
  deviceName?: string
  deviceType?: string
  status?: string
  protocolType?: string
}

import { ref, onUnmounted } from 'vue'
import { Client } from '@stomp/stompjs'
import SockJS from 'sockjs-client/dist/sockjs.min.js'
import { useMachinesStore } from '@/stores/machines'
import { useAlertsStore } from '@/stores/alerts'

export function useWebSocket() {
  const connected = ref(false)
  const machinesStore = useMachinesStore()
  const alertsStore   = useAlertsStore()
  let client = null

  function connect() {
    client = new Client({
      webSocketFactory: () => new SockJS('/ws'),
      onConnect: () => {
        connected.value = true
        console.log('WebSocket connected')

        // Subscribe to all machine metrics
        client.subscribe('/topic/machines', ({ body }) => {
          const event = JSON.parse(body)
          machinesStore.updateMetric(event)
        })

        // Subscribe to all alerts
        client.subscribe('/topic/alerts', ({ body }) => {
          const event = JSON.parse(body)
          alertsStore.addLiveAlert(event)
        })
      },
      onDisconnect: () => {
        connected.value = false
        console.log('WebSocket disconnected')
      },
      onStompError: (frame) => {
        console.error('STOMP error:', frame)
        connected.value = false
      },
      reconnectDelay: 3000
    })

    client.activate()
  }

  function disconnect() {
    if (client) { client.deactivate(); connected.value = false }
  }

  onUnmounted(disconnect)

  return { connected, connect, disconnect }
}

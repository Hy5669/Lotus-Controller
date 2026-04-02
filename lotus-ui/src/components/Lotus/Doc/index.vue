<template>
  <div>
    <svg-icon icon-class="question" @click="goto" />
  </div>
</template>

<script>
export default {
  name: 'LotusDoc',
  data() {
    return {
      url: 'https://github.com/yourusername/Lotus-Review-System'
    }
  },
  methods: {
    goto() {
      window.open(this.url)
    }
  }
}
</script>


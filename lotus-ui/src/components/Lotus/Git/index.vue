<template>
  <div>
    <svg-icon icon-class="github" @click="goto" />
  </div>
</template>

<script>
export default {
  name: 'LotusGit',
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


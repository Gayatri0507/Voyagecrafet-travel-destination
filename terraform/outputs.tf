output "server_public_ip" {
  description = "Public IP address of the VoyageCraft server"
  value       = aws_instance.voyagecraft.public_ip
}